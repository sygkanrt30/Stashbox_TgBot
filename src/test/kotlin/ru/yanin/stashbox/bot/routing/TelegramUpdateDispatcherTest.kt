package ru.yanin.stashbox.bot.routing

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.inOrder
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.CallbackQuery
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.chat.Chat
import org.telegram.telegrambots.meta.api.objects.message.Message
import ru.yanin.stashbox.bot.routing.filtration.DefaultFilterChain
import ru.yanin.stashbox.bot.routing.filtration.DefaultRequestMatchingRegistry
import ru.yanin.stashbox.bot.routing.filtration.FilterChain
import ru.yanin.stashbox.bot.routing.filtration.filters.Filter

@Tag("unit")
class TelegramUpdateDispatcherTest {
    private lateinit var router: TelegramUpdateRouter
    private lateinit var filterChain: FilterChain

    @BeforeEach
    fun setUp() {
        router = mock(TelegramUpdateRouter::class.java)
        filterChain = mock(FilterChain::class.java)
    }

    @Test
    fun `dispatch passes update through all filters and returns router result`() {
        val update = createUpdate("/start")
        val firstFilter = passingFilter(update)
        val secondFilter = passingFilter(update)
        `when`(filterChain.getFiltersFor(any())).thenReturn(listOf(firstFilter, secondFilter))
        val response = sendMessage("reply")
        `when`(router.handle(update)).thenReturn(response)
        val dispatcher = TelegramUpdateDispatcher(router, filterChain)

        val result = dispatcher.dispatch(update)

        assertThat(result).isSameAs(response)
        val inOrder = inOrder(firstFilter, secondFilter, router)
        inOrder.verify(firstFilter).filter(update)
        inOrder.verify(secondFilter).filter(update)
        inOrder.verify(router).handle(update)
        verifyNoMoreInteractions(firstFilter, secondFilter, router)
    }

    @Test
    fun `dispatch returns null and skips router when filter rejects update`() {
        val update = createUpdate("/start")
        val filter = rejectingFilter(update)
        `when`(filterChain.getFiltersFor(any())).thenReturn(listOf(filter))
        val dispatcher = TelegramUpdateDispatcher(router, filterChain)

        val result = dispatcher.dispatch(update)

        assertThat(result).isNull()
        verify(filter).filter(update)
        verifyNoInteractions(router)
    }

    @Test
    fun `dispatch does not apply remaining filters when one rejects update`() {
        val update = createUpdate("/start")
        val rejecting = rejectingFilter(update)
        val next = passingFilter(update)
        `when`(filterChain.getFiltersFor(any())).thenReturn(listOf(rejecting, next))
        val dispatcher = TelegramUpdateDispatcher(router, filterChain)

        val result = dispatcher.dispatch(update)

        assertThat(result).isNull()
        verify(rejecting).filter(update)
        verify(next, never()).filter(update)
        verifyNoInteractions(router)
    }

    @Test
    fun `dispatch routes update when there are no filters`() {
        val update = createUpdate("/start")
        `when`(filterChain.getFiltersFor(any())).thenReturn(emptyList())
        val response = sendMessage("update message")
        `when`(router.handle(update)).thenReturn(response)
        val dispatcher = TelegramUpdateDispatcher(router, filterChain)

        val result = dispatcher.dispatch(update)

        assertThat(result).isSameAs(response)
        verify(router).handle(update)
        verifyNoMoreInteractions(router)
    }

    @Test
    fun `dispatch routes callback query without a top level message`() {
        val message = createUpdate("callback message").message
        val callbackQuery = mock(CallbackQuery::class.java)
        `when`(callbackQuery.message).thenReturn(message)
        val update = Update().apply { setCallbackQuery(callbackQuery) }
        `when`(filterChain.getFiltersFor(null)).thenReturn(emptyList())
        val response = sendMessage("callback response")
        `when`(router.handle(update)).thenReturn(response)
        val dispatcher = TelegramUpdateDispatcher(router, filterChain)

        val result = dispatcher.dispatch(update)

        assertThat(result).isSameAs(response)
        verify(router).handle(update)
        verifyNoMoreInteractions(router)
    }

    @Test
    fun `dispatch resolves command path without bot mention`() {
        val update = createUpdate("/start@StashboxBot")
        `when`(filterChain.getFiltersFor(any())).thenReturn(emptyList())
        val dispatcher = TelegramUpdateDispatcher(router, filterChain)

        dispatcher.dispatch(update)

        verify(filterChain).getFiltersFor("/start")
    }

    @Test
    fun `dispatch resolves command path without arguments`() {
        val update = createUpdate("/start payload")
        `when`(filterChain.getFiltersFor(any())).thenReturn(emptyList())
        val dispatcher = TelegramUpdateDispatcher(router, filterChain)

        dispatcher.dispatch(update)

        verify(filterChain).getFiltersFor("/start")
    }

    @Test
    fun `dispatch keeps full text path for non-command message`() {
        val update = createUpdate("Create section")
        `when`(filterChain.getFiltersFor(any())).thenReturn(emptyList())
        val dispatcher = TelegramUpdateDispatcher(router, filterChain)

        dispatcher.dispatch(update)

        verify(filterChain).getFiltersFor("Create section")
    }

    @Test
    fun `dispatch passes null path when message has no text`() {
        val update = createUpdate(null)
        `when`(filterChain.getFiltersFor(any())).thenReturn(emptyList())
        val dispatcher = TelegramUpdateDispatcher(router, filterChain)

        dispatcher.dispatch(update)

        verify(filterChain).getFiltersFor(null)
    }

    @Test
    fun `dispatch skips filters excluded for update path`() {
        val firstFilter = FirstTestFilter()
        val secondFilter = SecondTestFilter()
        val chain =
            DefaultFilterChain(
                filters = listOf(firstFilter, secondFilter),
                registry = DefaultRequestMatchingRegistry().excludeFiltersFor("/start", FirstTestFilter::class),
            )
        val update = createUpdate("/start@StashboxBot")
        val response = sendMessage("reply")
        `when`(router.handle(update)).thenReturn(response)

        val result = TelegramUpdateDispatcher(router, chain).dispatch(update)

        assertThat(result).isSameAs(response)
        assertThat(firstFilter.processedUpdates).isEmpty()
        assertThat(secondFilter.processedUpdates).containsExactly(update)
    }

    private fun passingFilter(update: Update): Filter =
        mock(Filter::class.java).also { filter ->
            `when`(filter.filter(update)).thenReturn(true)
        }

    private fun rejectingFilter(update: Update): Filter =
        mock(Filter::class.java).also { filter ->
            `when`(filter.filter(update)).thenReturn(false)
        }

    private fun createUpdate(messageText: String?): Update {
        val sender = User.builder()
            .id(USER_ID)
            .firstName("Test")
            .isBot(false)
            .build()
        val chat = Chat.builder()
            .id(CHAT_ID)
            .type("private")
            .build()
        val messageBuilder = Message.builder()
            .messageId(1)
            .from(sender)
            .chat(chat)
        messageText?.let { messageBuilder.text(it) }
        return Update().apply { message = messageBuilder.build() }
    }

    private fun sendMessage(text: String): BotApiMethod<*> =
        SendMessage.builder()
            .chatId(CHAT_ID.toString())
            .text(text)
            .build()

    private open class TestFilter : Filter {
        val processedUpdates = mutableListOf<Update>()

        override fun filter(update: Update): Boolean {
            processedUpdates += update
            return true
        }

        override fun getFilterName(): String = javaClass.simpleName
    }

    private class FirstTestFilter : TestFilter()

    private class SecondTestFilter : TestFilter()

    private companion object {
        private const val USER_ID = 42L
        private const val CHAT_ID = 100L
    }
}
