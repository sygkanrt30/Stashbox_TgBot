package ru.yanin.stashbox.bot.handlers.action.item

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.argThat
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.CallbackQuery
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramCallbackPrefixes
import ru.yanin.stashbox.bot.message.MediaItemSender
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.dto.MediaAttachmentDto
import ru.yanin.stashbox.dto.MediaItemDto
import ru.yanin.stashbox.service.item.attachment.ItemMediaService
import ru.yanin.stashbox.service.state.StateService
import java.util.UUID

@Tag("unit")
class ChooseMediaTypeActionHandlerTest {
    private val service = mock(ItemMediaService::class.java)
    private val sender = mock(MediaItemSender::class.java)
    private val factory = mock(MessageFactory::class.java)
    private val state = mock(StateService::class.java)
    private val client = mock(TelegramClient::class.java)
    private val handler = ChooseMediaTypeActionHandler(
        service,
        sender,
        factory,
        state,
        TelegramCallbackPrefixes("contentType:", "mediaType:", "section:"),
        client,
    )

    @Test
    fun `sends selected media and resets state`() {
        val item = MediaItemDto(UUID.randomUUID(), "Caption", listOf(MediaAttachmentDto(MediaType.VIDEO, "video-id")))
        `when`(service.findByType(1, MediaType.VIDEO)).thenReturn(listOf(item))
        val update = update("mediaType:VIDEO")
        assertThat(handler.canHandle(update)).isTrue()

        handler.handle(update)

        verify(sender).send("123", item)
        verifyAcknowledged()
        verify(state).reset(1)
        verify(factory).createMessageWithItemManagementKeyboard("123", "Total quantity 1")
    }

    @Test
    fun `rejects unknown type without querying service`() {
        val update = update("mediaType:UNKNOWN")
        handler.handle(update)
        verifyAcknowledged()
        verify(factory).createMessageWithItemManagementKeyboard("123", MessageText.SORRY)
        verifyNoInteractions(service, sender, state)
    }

    private fun update(data: String): Update {
        val user = mock(User::class.java)
        `when`(user.id).thenReturn(1L)
        val message = mock(Message::class.java)
        `when`(message.chatId).thenReturn(123L)
        val callback = mock(CallbackQuery::class.java)
        `when`(callback.id).thenReturn("callback-id")
        `when`(callback.data).thenReturn(data)
        `when`(callback.from).thenReturn(user)
        `when`(callback.message).thenReturn(message)
        return Update().apply { callbackQuery = callback }
    }

    private fun verifyAcknowledged() {
        verify(client).execute(
            argThat<BotApiMethod<*>> {
                it is AnswerCallbackQuery && it.callbackQueryId == "callback-id"
            },
        )
    }
}
