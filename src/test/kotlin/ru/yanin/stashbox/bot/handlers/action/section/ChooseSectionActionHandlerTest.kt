package ru.yanin.stashbox.bot.handlers.action.section

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.CallbackQuery
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramCallbackPrefixes
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.section.CurrentSectionService
import java.util.UUID

@Tag("unit")
class ChooseSectionActionHandlerTest {
    private lateinit var messageFactory: MessageFactory
    private lateinit var telegramClient: TelegramClient
    private lateinit var currentSectionService: CurrentSectionService
    private lateinit var handler: ChooseSectionActionHandler

    @BeforeEach
    fun setUp() {
        messageFactory = mock(MessageFactory::class.java)
        telegramClient = mock(TelegramClient::class.java)
        currentSectionService = mock(CurrentSectionService::class.java)
        handler = ChooseSectionActionHandler(
            messageFactory,
            telegramClient,
            currentSectionService,
            TelegramCallbackPrefixes("contentType:", "mediaType:", "section:"),
        )
    }

    @Test
    fun `canHandle accepts section callback`() {
        val update = createUpdate(USER_ID, CHAT_ID, SECTION_ID)

        assertThat(handler.canHandle(update)).isTrue()
    }

    @Test
    fun `canHandle rejects other callbacks and messages`() {
        val otherCallback = Update().apply {
            callbackQuery = mock(CallbackQuery::class.java).also {
                `when`(it.data).thenReturn("other:$SECTION_ID")
            }
        }
        val regularMessage = Update()

        assertThat(handler.canHandle(otherCallback)).isFalse()
        assertThat(handler.canHandle(regularMessage)).isFalse()
    }

    @Test
    fun `handle sets current section sends confirmation and answers callback`() {
        val update = createUpdate(USER_ID, CHAT_ID, SECTION_ID)
        val sectionName = "Inbox"
        val confirmation = createConfirmation(CHAT_ID.toString())
        `when`(currentSectionService.setCurrentSection(USER_ID, SECTION_ID)).thenReturn(sectionName)
        `when`(messageFactory.createChosenSectionMessage(CHAT_ID.toString(), sectionName)).thenReturn(confirmation)

        val result = handler.handle(update)

        assertThat(result).isInstanceOf(AnswerCallbackQuery::class.java)
        assertThat((result as AnswerCallbackQuery).callbackQueryId)
            .isEqualTo(CALLBACK_ID)
        verify(currentSectionService).setCurrentSection(USER_ID, SECTION_ID)
        verify(messageFactory).createChosenSectionMessage(CHAT_ID.toString(), sectionName)
        verify(telegramClient).execute(confirmation)
        verifyNoMoreInteractions(currentSectionService, messageFactory, telegramClient)
    }

    @Test
    fun `handle sends sorry message when setting current section fails`() {
        val update = createUpdate(USER_ID, CHAT_ID, SECTION_ID)
        val sorryMessage = createConfirmation(CHAT_ID.toString())
        `when`(currentSectionService.setCurrentSection(USER_ID, SECTION_ID))
            .thenThrow(IllegalArgumentException("Section does not belong to user"))
        `when`(messageFactory.createMessageWithSectionManagementKeyboard(CHAT_ID.toString(), MessageText.SORRY))
            .thenReturn(sorryMessage)

        val result = handler.handle(update)

        assertThat(result).isInstanceOf(AnswerCallbackQuery::class.java)
        assertThat((result as AnswerCallbackQuery).callbackQueryId)
            .isEqualTo(CALLBACK_ID)
        verify(currentSectionService).setCurrentSection(USER_ID, SECTION_ID)
        verify(messageFactory).createMessageWithSectionManagementKeyboard(CHAT_ID.toString(), MessageText.SORRY)
        verify(telegramClient).execute(sorryMessage)
        verify(messageFactory, never()).createChosenSectionMessage(anyString(), anyString())
        verifyNoMoreInteractions(currentSectionService, messageFactory, telegramClient)
    }

    private fun createUpdate(userId: Long, chatId: Long, sectionId: UUID): Update {
        val sender = mock(User::class.java)
        `when`(sender.id).thenReturn(userId)
        val message = mock(Message::class.java)
        `when`(message.from).thenReturn(sender)
        `when`(message.chatId).thenReturn(chatId)
        val callback = mock(CallbackQuery::class.java)
        `when`(callback.id).thenReturn(CALLBACK_ID)
        `when`(callback.data).thenReturn("section:$sectionId")
        `when`(callback.from).thenReturn(sender)
        `when`(callback.message).thenReturn(message)
        return Update().apply {
            callbackQuery = callback
        }
    }

    private fun createConfirmation(chatId: String): BotApiMethod<*> = SendMessage.builder()
        .chatId(chatId)
        .text("Chosen section")
        .build()

    private companion object {
        const val USER_ID = 42L
        const val CHAT_ID = 123L
        const val CALLBACK_ID = "callback-1"
        val SECTION_ID: UUID = UUID.fromString("a9b08a4d-ea43-4482-bc95-4634b26519ae")
    }
}
