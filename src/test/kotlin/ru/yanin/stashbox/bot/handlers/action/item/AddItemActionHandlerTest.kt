package ru.yanin.stashbox.bot.handlers.action.item

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.mockito.Mockito.*
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.chat.Chat
import org.telegram.telegrambots.meta.api.objects.message.Message
import ru.yanin.stashbox.bot.handlers.action.Action
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService
import kotlin.test.Test

@Tag("unit")
class AddItemActionHandlerTest {
    private lateinit var stateService: StateService
    private lateinit var messageFactory: MessageFactory
    private lateinit var handler: AddItemActionHandler

    @BeforeEach
    fun setup() {
        stateService = mock(StateService::class.java)
        messageFactory = mock(MessageFactory::class.java)
        handler = AddItemActionHandler(stateService, messageFactory)
    }

    @Test
    fun `should handle add information action`() {
        val update = createUpdate(Action.ADD_ITEM.txt)

        assertThat(handler.canHandle(update)).isTrue()
    }

    @Test
    fun `should handle add information action with surrounding whitespace`() {
        val update = createUpdate("  ${Action.ADD_ITEM.txt}  ")

        assertThat(handler.canHandle(update)).isTrue()
    }

    @Test
    fun `should not handle a different action`() {
        val update = createUpdate(Action.SEARCH_ITEMS.txt)

        assertThat(handler.canHandle(update)).isFalse()
    }

    @Test
    fun `should update state and return enter item message`() {
        val userId = 123L
        val chatId = 456L
        val update = createUpdate(Action.ADD_ITEM.txt, userId, chatId)
        val enterItemMessage = SendMessage.builder()
            .chatId(chatId.toString())
            .text(MessageText.ENTER_ITEM.value)
            .build()
        `when`(
            messageFactory.createMessageWithCanselReplyKeyboard(
                chatId.toString(),
                MessageText.ENTER_ITEM.value,
            ),
        ).thenReturn(enterItemMessage)

        val result = handler.handle(update)

        verify(stateService).updateState(userId, State.ADD_ITEM)
        assertThat(result).isSameAs(enterItemMessage)
    }

    private fun createUpdate(text: String, userId: Long = 123L, chatId: Long = 456L): Update {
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
}
