package ru.yanin.stashbox.bot.handlers.action.item

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse
import ru.yanin.stashbox.service.item.type.ActionWithContentTypeResolver
import ru.yanin.stashbox.service.state.StateService

@Component
class ChooseContentTypeActionHandler(
    private val messageFactory: MessageFactory,
    private val telegramClient: TelegramClient,
    private val contentTypeResolver: ActionWithContentTypeResolver,
    private val stateService: StateService,
) : TelegramUpdateHandler {
    companion object {
        private const val CALLBACK_VALUE_PREFIX = "contentType:"
        private const val PHOTO_CAPTION_LIMIT = 1024
        private val log = LoggerFactory.getLogger(ChooseContentTypeActionHandler::class.java)
    }

    override fun canHandle(update: Update): Boolean {
        if (update.hasCallbackQuery()) {
            val data = update.callbackQuery.data
            return data != null && data.startsWith(CALLBACK_VALUE_PREFIX)
        }
        return false
    }

    override fun handle(update: Update): BotApiMethod<*>? {
        val callbackQuery = update.callbackQuery
        val userId = callbackQuery.from.id
        val contentType = ContentType.valueOf(callbackQuery.data.substring(CALLBACK_VALUE_PREFIX.length))
        val chatId = callbackQuery.message.chatId.toString()

        val itemsByContentTypeAnswer = contentTypeResolver.resolve(contentType, userId)
        if (itemsByContentTypeAnswer.shouldSendMessageWithMediaType) {
            telegramClient.execute(
                messageFactory.createMessageWithCanselReplyKeyboard(
                    chatId,
                    MessageText.CHOOSE_MEDIA_TYPE.value,
                ),
            )
            return messageFactory.createChooseMediaTypeMessage(chatId, userId)
        }

        if (itemsByContentTypeAnswer.withException || itemsByContentTypeAnswer.items.isEmpty()) {
            return messageFactory.createMessageWithItemManagementKeyboard(chatId, MessageText.SORRY)
        }

        sendItems(itemsByContentTypeAnswer, chatId)
        resetState(userId)

        return messageFactory.createMessageWithItemManagementKeyboard(
            chatId = chatId,
            text = "Total quantity ${itemsByContentTypeAnswer.items.size}",
        )
    }

    private fun sendItems(
        itemsByContentTypeAnswer: ItemsByContentTypeResponse,
        chatId: String,
    ) {
        itemsByContentTypeAnswer.items.forEach { item ->
            if (itemsByContentTypeAnswer.isArticle && item.telegramFileId.isNotBlank()) {
                val caption = item.text.takeIf { it.length <= PHOTO_CAPTION_LIMIT }.orEmpty()
                telegramClient.execute(messageFactory.createArticleMessage(chatId, caption, item.telegramFileId))
                if (item.text.length > PHOTO_CAPTION_LIMIT) {
                    telegramClient.execute(messageFactory.createTextItemMessage(chatId, item.text))
                }
            } else {
                telegramClient.execute(messageFactory.createTextItemMessage(chatId, item.text))
            }
        }
    }

    private fun resetState(userId: Long) {
        try {
            stateService.reset(userId)
        } catch (e: Exception) {
            log.error("Exception while reset state for user = $userId", e)
        }
    }
}
