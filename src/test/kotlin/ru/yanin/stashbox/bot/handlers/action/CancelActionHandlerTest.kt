package ru.yanin.stashbox.bot.handlers.action

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.mockito.Mockito.*
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.chat.Chat
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.ActionState
import ru.yanin.stashbox.service.item.ItemCreationService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService
import kotlin.test.Test

@Tag("unit")
class CancelActionHandlerTest {
    private val userId = 123L
    private val chatId = 456L
    private lateinit var stateService: StateService
    private lateinit var telegramClient: TelegramClient
    private lateinit var itemService: ItemCreationService
    private lateinit var messageFactory: MessageFactory
    private lateinit var handler: CancelActionHandler

    @BeforeEach
    fun setup() {
        stateService = mock(StateService::class.java)
        telegramClient = mock(TelegramClient::class.java)
        itemService = mock(ItemCreationService::class.java)
        messageFactory = mock(MessageFactory::class.java)
        handler = CancelActionHandler(stateService, telegramClient, itemService, messageFactory)
    }

    @ParameterizedTest
    @EnumSource(
        value = State::class,
        names = ["CREATE_SECTION", "DELETE_SECTION", "DELETE_ALL_SECTIONS"],
    )
    fun `should ask to choose a section for section states`(state: State) {
        val update = createUpdate()
        val cancelMessage = mock(BotApiMethod::class.java)
        val selectSectionMessage = mock(BotApiMethod::class.java)
        `when`(stateService.loadCurrentState(userId)).thenReturn(ActionState(userId, state))
        `when`(messageFactory.createCancelSuccessMessageInSectionManagementLevel(chatId.toString()))
            .thenReturn(cancelMessage)
        `when`(messageFactory.createSelectSectionMessage(chatId.toString(), userId))
            .thenReturn(selectSectionMessage)

        val result = handler.handle(update)

        assertThat(result).isNull()
        verify(stateService).reset(userId)
        verify(telegramClient).execute(cancelMessage)
        verify(telegramClient).execute(selectSectionMessage)
        verifyNoInteractions(itemService)
    }

    @Test
    fun `should ask to choose a section when current state is idle without resetting state`() {
        `when`(stateService.loadCurrentState(userId)).thenReturn(ActionState(userId, State.IDLE))
        val cancelMessage = mock(BotApiMethod::class.java)
        val selectSectionMessage = mock(BotApiMethod::class.java)
        `when`(messageFactory.createCancelSuccessMessageInSectionManagementLevel(chatId.toString()))
            .thenReturn(cancelMessage)
        `when`(messageFactory.createSelectSectionMessage(chatId.toString(), userId))
            .thenReturn(selectSectionMessage)

        val result = handler.handle(createUpdate())

        assertThat(result).isNull()
        verify(stateService, never()).reset(userId)
        verify(telegramClient).execute(cancelMessage)
        verify(telegramClient).execute(selectSectionMessage)
        verifyNoInteractions(itemService)
    }

    @Test
    fun `should return item management cancel message for item state`() {
        val cancelMessage = mock(BotApiMethod::class.java)
        `when`(stateService.loadCurrentState(userId)).thenReturn(ActionState(userId, State.ADD_ITEM))
        `when`(messageFactory.createCancelSuccessMessageInItemManagementLevel(chatId.toString()))
            .thenReturn(cancelMessage)

        val result = handler.handle(createUpdate())

        assertThat(result).isSameAs(cancelMessage)
        verify(stateService).reset(userId)
        verify(itemService).cancel(userId)
        verify(messageFactory, never()).createCancelSuccessMessageInSectionManagementLevel(anyString())
        verify(messageFactory, never()).createSelectSectionMessage(anyString(), anyLong())
        verifyNoInteractions(telegramClient)
    }

    @Test
    fun `should handle cancel action with surrounding whitespace`() {
        assertThat(handler.canHandle(createUpdate("  ${Action.CANCEL.txt}  "))).isTrue()
    }

    @Test
    fun `should not handle a different text action`() {
        assertThat(handler.canHandle(createUpdate("not cancel"))).isFalse()
    }

    @Test
    fun `should not handle update without message`() {
        assertThat(handler.canHandle(Update())).isFalse()
    }

    @Test
    fun `should not handle message without text`() {
        val sender = User.builder().id(userId).firstName("Test").isBot(false).build()
        val chat = Chat.builder().id(chatId).type("private").build()
        val message = Message.builder()
            .messageId(1)
            .from(sender)
            .chat(chat)
            .build()
        val update = Update().apply { setMessage(message) }

        assertThat(handler.canHandle(update)).isFalse()
    }

    private fun createUpdate(text: String = Action.CANCEL.txt): Update {
        val sender = User.builder().id(userId).firstName("Test").isBot(false).build()
        val chat = Chat.builder().id(chatId).type("private").build()
        val message = Message.builder()
            .messageId(1)
            .from(sender)
            .chat(chat)
            .text(text)
            .build()
        return Update().apply { setMessage(message) }
    }
}
