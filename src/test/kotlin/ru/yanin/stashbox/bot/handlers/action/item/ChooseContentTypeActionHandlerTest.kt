package ru.yanin.stashbox.bot.handlers.action.item

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.inOrder
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.CallbackQuery
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemTextContentTypeDto
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse
import ru.yanin.stashbox.service.item.type.ActionWithContentTypeResolver
import java.util.UUID

@Tag("unit")
class ChooseContentTypeActionHandlerTest {
    private lateinit var messageFactory: MessageFactory
    private lateinit var telegramClient: TelegramClient
    private lateinit var resolver: ActionWithContentTypeResolver
    private lateinit var handler: ChooseContentTypeActionHandler

    @BeforeEach
    fun setUp() {
        messageFactory = mock(MessageFactory::class.java)
        telegramClient = mock(TelegramClient::class.java)
        resolver = mock(ActionWithContentTypeResolver::class.java)
        handler = ChooseContentTypeActionHandler(messageFactory, telegramClient, resolver)
    }

    @Test
    fun `canHandle accepts content type callback`() {
        assertThat(handler.canHandle(createUpdate("contentType:TEXT"))).isTrue()
    }

    @Test
    fun `canHandle rejects other callback data`() {
        assertThat(handler.canHandle(createUpdate("section:TEXT"))).isFalse()
    }

    @Test
    fun `handle asks for media type when media selection is required`() {
        val cancel = message("cancel")
        val choose = message("choose")
        `when`(resolver.resolve(ContentType.MEDIA, USER_ID))
            .thenReturn(ItemsByContentTypeResponse(true, false, emptyList()))
        `when`(messageFactory.createCancelSuccessMessageInSectionManagementLevel(MessageText.CHOOSE_MEDIA_TYPE.value))
            .thenReturn(cancel)
        `when`(messageFactory.createChooseMediaTypeMessage(CHAT_ID, USER_ID)).thenReturn(choose)

        assertThat(handler.handle(createUpdate("contentType:MEDIA"))).isSameAs(choose)

        verify(resolver).resolve(ContentType.MEDIA, USER_ID)
        verify(messageFactory).createCancelSuccessMessageInSectionManagementLevel(MessageText.CHOOSE_MEDIA_TYPE.value)
        verify(telegramClient).execute(cancel)
        verify(messageFactory).createChooseMediaTypeMessage(CHAT_ID, USER_ID)
        verifyNoMoreInteractions(resolver, messageFactory, telegramClient)
    }

    @Test
    fun `handle returns sorry when resolver reports an exception even with items`() {
        val sorry = message("sorry")
        `when`(resolver.resolve(ContentType.TEXT, USER_ID))
            .thenReturn(ItemsByContentTypeResponse(false, true, listOf(item("ignored"))))
        `when`(messageFactory.createMessageWithItemManagementKeyboard(CHAT_ID, MessageText.SORRY))
            .thenReturn(sorry)

        assertThat(handler.handle(createUpdate("contentType:TEXT"))).isSameAs(sorry)

        verify(resolver).resolve(ContentType.TEXT, USER_ID)
        verify(messageFactory).createMessageWithItemManagementKeyboard(CHAT_ID, MessageText.SORRY)
        verifyNoInteractions(telegramClient)
        verifyNoMoreInteractions(resolver, messageFactory)
    }

    @Test
    fun `handle returns sorry when items are empty`() {
        val sorry = message("sorry")
        `when`(resolver.resolve(ContentType.LINK, USER_ID))
            .thenReturn(ItemsByContentTypeResponse(false, false, emptyList()))
        `when`(messageFactory.createMessageWithItemManagementKeyboard(CHAT_ID, MessageText.SORRY))
            .thenReturn(sorry)

        assertThat(handler.handle(createUpdate("contentType:LINK"))).isSameAs(sorry)

        verify(resolver).resolve(ContentType.LINK, USER_ID)
        verify(messageFactory).createMessageWithItemManagementKeyboard(CHAT_ID, MessageText.SORRY)
        verifyNoInteractions(telegramClient)
        verifyNoMoreInteractions(resolver, messageFactory)
    }

    @Test
    fun `handle sends each item in order and returns total quantity`() {
        val items = listOf(item("First"), item("Second"))
        val first = message("First")
        val second = message("Second")
        val total = message("Total quantity 2")
        `when`(resolver.resolve(ContentType.TEXT, USER_ID))
            .thenReturn(ItemsByContentTypeResponse(false, false, items))
        `when`(messageFactory.createTextItemMessage(CHAT_ID, "First")).thenReturn(first)
        `when`(messageFactory.createTextItemMessage(CHAT_ID, "Second")).thenReturn(second)
        `when`(messageFactory.createMessageWithItemManagementKeyboard(CHAT_ID, "Total quantity 2"))
            .thenReturn(total)

        assertThat(handler.handle(createUpdate("contentType:TEXT"))).isSameAs(total)

        verify(resolver).resolve(ContentType.TEXT, USER_ID)
        verify(messageFactory).createTextItemMessage(CHAT_ID, "First")
        verify(messageFactory).createTextItemMessage(CHAT_ID, "Second")
        verify(messageFactory).createMessageWithItemManagementKeyboard(CHAT_ID, "Total quantity 2")
        val order = inOrder(telegramClient)
        order.verify(telegramClient).execute(first)
        order.verify(telegramClient).execute(second)
        verifyNoMoreInteractions(resolver, messageFactory, telegramClient)
    }

    @Test
    fun `handle rejects unknown content type before resolving`() {
        assertThatThrownBy { handler.handle(createUpdate("contentType:UNKNOWN")) }
            .isInstanceOf(IllegalArgumentException::class.java)

        verifyNoInteractions(resolver, messageFactory, telegramClient)
    }

    private fun createUpdate(data: String?): Update {
        val sender = mock(User::class.java)
        `when`(sender.id).thenReturn(USER_ID)
        val message = mock(Message::class.java)
        `when`(message.chatId).thenReturn(CHAT_ID.toLong())
        val callback = mock(CallbackQuery::class.java)
        `when`(callback.data).thenReturn(data)
        `when`(callback.from).thenReturn(sender)
        `when`(callback.message).thenReturn(message)
        return Update().apply { callbackQuery = callback }
    }

    private fun item(text: String): ItemTextContentTypeDto =
        ItemTextContentTypeDto(UUID.randomUUID(), UUID.randomUUID(), text)

    private fun message(text: String): BotApiMethod<*> = SendMessage.builder().chatId(CHAT_ID).text(text).build()

    private companion object {
        const val USER_ID = 42L
        const val CHAT_ID = "123"
    }
}
