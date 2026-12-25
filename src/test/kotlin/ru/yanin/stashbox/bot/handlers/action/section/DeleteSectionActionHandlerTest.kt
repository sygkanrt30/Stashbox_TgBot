package ru.yanin.stashbox.bot.handlers.action.section

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.mockito.Mockito.*
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.chat.Chat
import org.telegram.telegrambots.meta.api.objects.message.Message
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.handlers.action.Action
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService
import java.util.*
import kotlin.test.Test

@Tag("unit")
class DeleteSectionActionHandlerTest {
    private lateinit var stateService: StateService
    private lateinit var messageFactory: MessageFactory
    private lateinit var deleteSectionActionHandler: TelegramUpdateHandler

    @BeforeEach
    fun setup() {
        stateService = mock(StateService::class.java)
        messageFactory = mock(MessageFactory::class.java)
        deleteSectionActionHandler = DeleteSectionActionHandler(stateService, messageFactory)
    }

    @Test
    fun `should update action state and return enter message`() {
        val userId = Random().nextLong()
        val chatId = Random().nextLong()
        val text = Action.DELETE_SECTION.txt
        val update = createUpdate(userId, chatId, text)
        val message = createEnterMessage(chatId.toString())
        `when`(
            messageFactory.createMessageWithCanselReplyKeyboard(
                chatId.toString(),
                MessageText.ENTER_SECTION_NAME.value,
            ),
        ).thenReturn(message)

        val result = deleteSectionActionHandler.handle(update)

        verify(stateService).updateState(userId, State.DELETE_SECTION)
        assertThat(result).isSameAs(message)
    }

    @Test
    fun `should not return enter message when state update throws exception`() {
        val userId = Random().nextLong()
        val chatId = Random().nextLong()
        val text = Action.DELETE_SECTION.txt
        val update = createUpdate(userId, chatId, text)
        `when`(stateService.updateState(userId, State.DELETE_SECTION))
            .thenThrow(RuntimeException::class.java)

        assertThatThrownBy { deleteSectionActionHandler.handle(update) }
            .isInstanceOf(RuntimeException::class.java)
        verify(messageFactory, never()).createMessageWithCanselReplyKeyboard(
            chatId.toString(),
            MessageText.ENTER_SECTION_NAME.value,
        )
    }

    private fun createUpdate(userId: Long, chatId: Long, text: String): Update {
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
            .text(text)
            .build()
        return Update().apply { setMessage(message) }
    }

    private fun createEnterMessage(chatId: String): BotApiMethod<*> = SendMessage.builder()
        .chatId(chatId)
        .text(MessageText.SELECT_SECTION.value)
        .build()
}
