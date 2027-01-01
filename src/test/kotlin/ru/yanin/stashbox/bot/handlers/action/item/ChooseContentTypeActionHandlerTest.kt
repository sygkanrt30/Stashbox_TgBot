package ru.yanin.stashbox.bot.handlers.action.item

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.argThat
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.inOrder
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto
import org.telegram.telegrambots.meta.api.objects.CallbackQuery
import org.telegram.telegrambots.meta.api.objects.InputFile
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramCallbackPrefixes
import ru.yanin.stashbox.bot.config.telegram.TelegramMediaLimits
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse
import ru.yanin.stashbox.dto.TextItemDto
import ru.yanin.stashbox.service.item.TelegramItemMessageService
import ru.yanin.stashbox.service.item.type.ActionWithContentTypeResolver
import ru.yanin.stashbox.service.state.StateService
import java.util.UUID

@Tag("unit")
class ChooseContentTypeActionHandlerTest {
    private lateinit var messageFactory: MessageFactory
    private lateinit var telegramClient: TelegramClient
    private lateinit var resolver: ActionWithContentTypeResolver
    private lateinit var handler: ChooseContentTypeActionHandler
    private lateinit var stateService: StateService
    private lateinit var itemMessageService: TelegramItemMessageService

    @BeforeEach
    fun setUp() {
        messageFactory = mock(MessageFactory::class.java)
        telegramClient = mock(TelegramClient::class.java)
        resolver = mock(ActionWithContentTypeResolver::class.java)
        stateService = mock(StateService::class.java)
        itemMessageService = mock(TelegramItemMessageService::class.java)
        handler = ChooseContentTypeActionHandler(
            messageFactory,
            telegramClient,
            resolver,
            stateService,
            TelegramCallbackPrefixes("contentType:", "mediaType:", "section:"),
            TelegramMediaLimits(1024, 10, 4096),
            itemMessageService,
        )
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
            .thenReturn(ItemsByContentTypeResponse(shouldSendMessageWithMediaType = true))
        `when`(messageFactory.createMessageWithCanselReplyKeyboard(CHAT_ID, (MessageText.CHOOSE_MEDIA_TYPE.value)))
            .thenReturn(cancel)
        `when`(messageFactory.createChooseMediaTypeMessage(CHAT_ID, USER_ID)).thenReturn(choose)

        assertThat(handler.handle(createUpdate("contentType:MEDIA"))).isSameAs(choose)

        verify(resolver).resolve(ContentType.MEDIA, USER_ID)
        verify(messageFactory).createMessageWithCanselReplyKeyboard(CHAT_ID, (MessageText.CHOOSE_MEDIA_TYPE.value))
        verify(telegramClient).execute(cancel)
        verify(messageFactory).createChooseMediaTypeMessage(CHAT_ID, USER_ID)
        verifyAcknowledged()
        verifyNoMoreInteractions(resolver, messageFactory, telegramClient)
    }

    @Test
    fun `handle returns sorry when resolver reports an exception even with items`() {
        val sorry = message("sorry")
        `when`(resolver.resolve(ContentType.TEXT, USER_ID))
            .thenReturn(ItemsByContentTypeResponse(withException = true, items = listOf(item("ignored"))))
        `when`(messageFactory.createMessageWithItemManagementKeyboard(CHAT_ID, MessageText.SORRY))
            .thenReturn(sorry)

        assertThat(handler.handle(createUpdate("contentType:TEXT"))).isSameAs(sorry)

        verify(resolver).resolve(ContentType.TEXT, USER_ID)
        verify(messageFactory).createMessageWithItemManagementKeyboard(CHAT_ID, MessageText.SORRY)
        verifyAcknowledged()
        verifyNoMoreInteractions(telegramClient)
        verifyNoMoreInteractions(resolver, messageFactory)
    }

    @Test
    fun `handle returns sorry when items are empty`() {
        val sorry = message("sorry")
        `when`(resolver.resolve(ContentType.LINK, USER_ID))
            .thenReturn(ItemsByContentTypeResponse())
        `when`(messageFactory.createMessageWithItemManagementKeyboard(CHAT_ID, MessageText.SORRY))
            .thenReturn(sorry)

        assertThat(handler.handle(createUpdate("contentType:LINK"))).isSameAs(sorry)

        verify(resolver).resolve(ContentType.LINK, USER_ID)
        verify(messageFactory).createMessageWithItemManagementKeyboard(CHAT_ID, MessageText.SORRY)
        verifyAcknowledged()
        verifyNoMoreInteractions(telegramClient)
        verifyNoMoreInteractions(resolver, messageFactory)
    }

    @Test
    fun `handle sends each item in order and returns total quantity`() {
        val items = listOf(item("First"), item("Second"))
        val first = message("First")
        val second = message("Second")
        val total = message("Total quantity 2")
        doReturn(sentMessage(101)).`when`(telegramClient).execute(first)
        doReturn(sentMessage(102)).`when`(telegramClient).execute(second)
        `when`(resolver.resolve(ContentType.TEXT, USER_ID))
            .thenReturn(ItemsByContentTypeResponse(items = items))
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
        verify(itemMessageService).create(123L, 101, items[0].id)
        verify(itemMessageService).create(123L, 102, items[1].id)
        verifyAcknowledged()
        verifyNoMoreInteractions(resolver, messageFactory, telegramClient)
    }

    @Test
    fun `handle sends article photo with caption`() {
        val article = item("Article").copy(telegramFileId = "photo-id")
        val photo = SendPhoto.builder().chatId(CHAT_ID).photo(InputFile("photo-id")).caption("Article").build()
        doReturn(sentMessage(103)).`when`(telegramClient).execute(photo)
        `when`(resolver.resolve(ContentType.ARTICLE, USER_ID))
            .thenReturn(ItemsByContentTypeResponse(isArticle = true, items = listOf(article)))
        `when`(messageFactory.createArticleMessage(CHAT_ID, "Article", "photo-id")).thenReturn(photo)

        handler.handle(createUpdate("contentType:ARTICLE"))

        verify(telegramClient).execute(photo)
        verify(itemMessageService).create(123L, 103, article.id)
        verify(messageFactory).createArticleMessage(CHAT_ID, "Article", "photo-id")
    }

    @Test
    fun `handle sends long article text separately after photo`() {
        val text = "a".repeat(1025)
        val article = item(text).copy(telegramFileId = "photo-id")
        val photo = SendPhoto.builder().chatId(CHAT_ID).photo(InputFile("photo-id")).build()
        val textMessage = message(text)
        doReturn(sentMessage(104)).`when`(telegramClient).execute(photo)
        doReturn(sentMessage(105)).`when`(telegramClient).execute(textMessage)
        `when`(resolver.resolve(ContentType.ARTICLE, USER_ID))
            .thenReturn(ItemsByContentTypeResponse(isArticle = true, items = listOf(article)))
        `when`(messageFactory.createArticleMessage(CHAT_ID, "", "photo-id")).thenReturn(photo)
        `when`(messageFactory.createTextItemMessage(CHAT_ID, text)).thenReturn(textMessage)

        handler.handle(createUpdate("contentType:ARTICLE"))

        val order = inOrder(telegramClient)
        order.verify(telegramClient).execute(photo)
        order.verify(telegramClient).execute(textMessage)
        verify(itemMessageService).create(123L, 104, article.id)
        verify(itemMessageService).create(123L, 105, article.id)
    }

    @Test
    fun `handle rejects unknown content type before resolving`() {
        assertThatThrownBy { handler.handle(createUpdate("contentType:UNKNOWN")) }
            .isInstanceOf(IllegalArgumentException::class.java)

        verifyAcknowledged()
        verifyNoInteractions(resolver, messageFactory)
    }

    private fun createUpdate(data: String?): Update {
        val sender = mock(User::class.java)
        `when`(sender.id).thenReturn(USER_ID)
        val message = mock(Message::class.java)
        `when`(message.chatId).thenReturn(CHAT_ID.toLong())
        val callback = mock(CallbackQuery::class.java)
        `when`(callback.id).thenReturn("callback-id")
        `when`(callback.data).thenReturn(data)
        `when`(callback.from).thenReturn(sender)
        `when`(callback.message).thenReturn(message)
        return Update().apply { callbackQuery = callback }
    }

    private fun item(text: String): TextItemDto =
        TextItemDto(UUID.randomUUID(), UUID.randomUUID(), text)

    private fun verifyAcknowledged() {
        verify(telegramClient).execute(
            argThat<BotApiMethod<*>> {
                it is AnswerCallbackQuery && it.callbackQueryId == "callback-id"
            },
        )
    }

    private fun message(text: String): BotApiMethod<*> = SendMessage.builder().chatId(CHAT_ID).text(text).build()

    private fun sentMessage(id: Int): Message = mock(Message::class.java).also {
        `when`(it.messageId).thenReturn(id)
    }

    private companion object {
        const val USER_ID = 42L
        const val CHAT_ID = "123"
    }
}
