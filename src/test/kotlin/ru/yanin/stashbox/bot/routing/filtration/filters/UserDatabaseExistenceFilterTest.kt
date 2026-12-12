package ru.yanin.stashbox.bot.routing.filtration.filters

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`
import org.springframework.core.Ordered
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.CallbackQuery
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.chat.Chat
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.user.UserService

@Tag("unit")
class UserDatabaseExistenceFilterTest {
    private lateinit var userService: UserService
    private lateinit var messageFactory: MessageFactory
    private lateinit var telegramClient: TelegramClient
    private lateinit var subject: UserDatabaseExistenceFilter

    @BeforeEach
    fun setUp() {
        userService = mock(UserService::class.java)
        messageFactory = mock(MessageFactory::class.java)
        telegramClient = mock(TelegramClient::class.java)
        subject = UserDatabaseExistenceFilter(userService, messageFactory, telegramClient)
    }

    @Test
    fun `filter passes update when user exists in database`() {
        val update = createUpdate(USER_ID, CHAT_ID)
        `when`(userService.exists(USER_ID)).thenReturn(true)

        val result = subject.filter(update)

        assertThat(result).isTrue()
        verify(userService).exists(USER_ID)
        verifyNoInteractions(messageFactory, telegramClient)
    }

    @Test
    fun `filter rejects update and sends start command message when user doesn't exist`() {
        val update = createUpdate(USER_ID, CHAT_ID)
        val message = createDoStartMessage(CHAT_ID.toString())
        `when`(userService.exists(USER_ID)).thenReturn(false)
        `when`(messageFactory.createDoStartCommandFirstlyMessage(CHAT_ID.toString())).thenReturn(message)

        val result = subject.filter(update)

        assertThat(result).isFalse()
        verify(userService).exists(USER_ID)
        verify(messageFactory).createDoStartCommandFirstlyMessage(CHAT_ID.toString())
        verify(telegramClient).execute(message)
    }

    @Test
    fun `filter supports callback queries`() {
        val sender = User.builder()
            .id(USER_ID)
            .firstName("Test")
            .isBot(false)
            .build()
        val message = createUpdate(USER_ID, CHAT_ID).message
        val callbackQuery = mock(CallbackQuery::class.java)
        `when`(callbackQuery.from).thenReturn(sender)
        `when`(callbackQuery.message).thenReturn(message)
        val update = Update().apply { setCallbackQuery(callbackQuery) }
        `when`(userService.exists(USER_ID)).thenReturn(true)

        val result = subject.filter(update)

        assertThat(result).isTrue()
        verify(userService).exists(USER_ID)
        verifyNoInteractions(messageFactory, telegramClient)
    }

    @Test
    fun `filter returns its name and has correct order`() {
        assertThat(subject.getFilterName()).isEqualTo(UserDatabaseExistenceFilter::class.java.simpleName)
        assertThat(subject.order).isEqualTo(Ordered.HIGHEST_PRECEDENCE + 1)
    }

    private fun createUpdate(userId: Long, chatId: Long): Update {
        val sender = User.builder()
            .id(userId)
            .firstName("Test")
            .isBot(false)
            .build()
        val chat = Chat.builder()
            .id(chatId)
            .type("private")
            .build()
        val message = Message.builder()
            .messageId(1)
            .from(sender)
            .chat(chat)
            .text("/sections")
            .build()
        return Update().apply { setMessage(message) }
    }

    private fun createDoStartMessage(chatId: String): SendMessage = SendMessage.builder()
        .chatId(chatId)
        .text("Start the bot first")
        .build()

    private companion object {
        private const val USER_ID = 42L
        private const val CHAT_ID = 100L
    }
}
