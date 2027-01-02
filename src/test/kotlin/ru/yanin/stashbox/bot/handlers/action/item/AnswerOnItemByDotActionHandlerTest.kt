package ru.yanin.stashbox.bot.handlers.action.item

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.message.Message
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.ActionState
import ru.yanin.stashbox.service.item.ItemService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Tag("unit")
class AnswerOnItemByDotActionHandlerTest {
    private val stateService = mock(StateService::class.java)
    private val messageFactory = mock(MessageFactory::class.java)
    private val itemService = mock(ItemService::class.java)
    private val handler = AnswerOnItemByDotActionHandler(stateService, messageFactory, itemService, ".")

    @Test
    fun `handles only a reply containing the configured dot`() {
        assertThat(handler.canHandle(update(" . "))).isTrue()
        assertThat(handler.canHandle(update("other"))).isFalse()
        assertThat(handler.canHandle(update(".", reply = false))).isFalse()
        assertThat(handler.canHandle(update(null))).isFalse()
        assertThat(handler.canHandle(Update())).isFalse()
    }

    @Test
    fun `ignores reply outside delete state`() {
        `when`(stateService.loadCurrentState(USER_ID)).thenReturn(ActionState(USER_ID, State.IDLE))

        assertThat(handler.handle(update("."))).isNull()

        verifyNoInteractions(itemService, messageFactory)
    }

    @Test
    fun `deletes item using replied message id and returns success`() {
        givenDeleteState()
        `when`(itemService.deleteItem(CHAT_ID, REPLIED_MESSAGE_ID)).thenReturn(true)
        val response = givenResponse(MessageText.ITEM_DELETED)

        assertThat(handler.handle(update("."))).isSameAs(response)

        verify(itemService).deleteItem(CHAT_ID, REPLIED_MESSAGE_ID)
        verify(messageFactory).createMessageWithItemManagementKeyboard(CHAT_ID.toString(), MessageText.ITEM_DELETED)
    }

    @Test
    fun `returns item missing response when deletion returns false`() {
        givenDeleteState()
        `when`(itemService.deleteItem(CHAT_ID, REPLIED_MESSAGE_ID)).thenReturn(false)
        val response = givenResponse(MessageText.ITEM_DOESNT_DELETED)

        assertThat(handler.handle(update("."))).isSameAs(response)

        verify(itemService).deleteItem(CHAT_ID, REPLIED_MESSAGE_ID)
    }

    @Test
    fun `returns sorry when deletion fails`() {
        givenDeleteState()
        `when`(itemService.deleteItem(CHAT_ID, REPLIED_MESSAGE_ID)).thenThrow(IllegalStateException())
        val response = givenResponse(MessageText.SORRY)

        assertThat(handler.handle(update("."))).isSameAs(response)

        verify(itemService).deleteItem(CHAT_ID, REPLIED_MESSAGE_ID)
    }

    private fun givenDeleteState() {
        `when`(stateService.loadCurrentState(USER_ID)).thenReturn(ActionState(USER_ID, State.DELETE_ITEM))
    }

    private fun givenResponse(text: MessageText): SendMessage {
        val response = SendMessage.builder().chatId(CHAT_ID.toString()).text(text.value).build()
        `when`(messageFactory.createMessageWithItemManagementKeyboard(CHAT_ID.toString(), text)).thenReturn(response)
        return response
    }

    private fun update(text: String?, reply: Boolean = true): Update {
        val user = mock(User::class.java)
        `when`(user.id).thenReturn(USER_ID)
        val message = mock(Message::class.java)
        `when`(message.from).thenReturn(user)
        `when`(message.chatId).thenReturn(CHAT_ID)
        `when`(message.messageId).thenReturn(99)
        `when`(message.hasText()).thenReturn(text != null)
        `when`(message.text).thenReturn(text)
        if (reply) {
            val replied = mock(Message::class.java)
            `when`(replied.messageId).thenReturn(REPLIED_MESSAGE_ID)
            `when`(message.replyToMessage).thenReturn(replied)
        }
        return Update().apply { setMessage(message) }
    }

    private companion object {
        const val USER_ID = 1L
        const val CHAT_ID = 10L
        const val REPLIED_MESSAGE_ID = 42
    }
}
