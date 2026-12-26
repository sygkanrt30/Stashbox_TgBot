package ru.yanin.stashbox.bot.handlers.action.item

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.service.item.type.ActionWithContentTypeResolver

@Component
class ChooseContentTypeActionHandler(
    private val messageFactory: MessageFactory,
    private val telegramClient: TelegramClient,
    private val contentTypeResolver: ActionWithContentTypeResolver,
) : TelegramUpdateHandler {
    companion object {
        private const val CALLBACK_VALUE_PREFIX = "contentType:"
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
                messageFactory.createCancelSuccessMessageInSectionManagementLevel(
                    MessageText.CHOOSE_MEDIA_TYPE.value,
                ),
            )
            return messageFactory.createChooseMediaTypeMessage(chatId, userId)
        }

        if (itemsByContentTypeAnswer.withException || itemsByContentTypeAnswer.items.isEmpty()) {
            return messageFactory.createMessageWithItemManagementKeyboard(chatId, MessageText.SORRY)
        }

        itemsByContentTypeAnswer.items.forEach { item ->
            telegramClient.execute(messageFactory.createTextItemMessage(chatId, item.text))
        }
        return messageFactory.createMessageWithItemManagementKeyboard(
            chatId = chatId,
            text = "Total quantity ${itemsByContentTypeAnswer.items.size}",
        )
    }
}
