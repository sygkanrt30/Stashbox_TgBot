package ru.yanin.stashbox.bot.handlers.action.item

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramCallbackPrefixes
import ru.yanin.stashbox.bot.config.telegram.TelegramMediaLimits
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse
import ru.yanin.stashbox.service.item.TelegramItemMessageService
import ru.yanin.stashbox.service.item.type.ActionWithContentTypeResolver
import ru.yanin.stashbox.service.state.StateService

@Component
class ChooseContentTypeActionHandler(
    private val messageFactory: MessageFactory,
    private val telegramClient: TelegramClient,
    private val contentTypeResolver: ActionWithContentTypeResolver,
    private val stateService: StateService,
    private val prefixes: TelegramCallbackPrefixes,
    private val mediaLimits: TelegramMediaLimits,
    private val itemMessageService: TelegramItemMessageService,
) : TelegramUpdateHandler {
    companion object {
        private val log = LoggerFactory.getLogger(ChooseContentTypeActionHandler::class.java)
    }

    override fun canHandle(update: Update): Boolean {
        if (update.hasCallbackQuery()) {
            val data = update.callbackQuery.data
            return data != null && data.startsWith(prefixes.contentTypePrefix)
        }
        return false
    }

    override fun handle(update: Update): BotApiMethod<*>? {
        val callbackQuery = update.callbackQuery
        telegramClient.execute(AnswerCallbackQuery(callbackQuery.id))
        val userId = callbackQuery.from.id
        val contentType = ContentType.valueOf(callbackQuery.data.substring(prefixes.contentTypePrefix.length))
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
                val caption = item.text.takeIf { it.length <= mediaLimits.captionLimit }.orEmpty()
                val sent = telegramClient.execute(messageFactory.createArticleMessage(chatId, caption, item.telegramFileId))
                itemMessageService.create(chatId.toLong(), sent.messageId, item.id)
                if (item.text.length > mediaLimits.captionLimit) {
                    val text = telegramClient.execute(messageFactory.createTextItemMessage(chatId, item.text)) as Message
                    itemMessageService.create(chatId.toLong(), text.messageId, item.id)
                }
            } else {
                val sent = telegramClient.execute(messageFactory.createTextItemMessage(chatId, item.text)) as Message
                itemMessageService.create(chatId.toLong(), sent.messageId, item.id)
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
