package ru.yanin.stashbox.bot.handlers.action.item

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramCallbackPrefixes
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.message.MediaItemSender
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.service.item.attachment.ItemMediaService
import ru.yanin.stashbox.service.state.StateService

@Component
class ChooseMediaTypeActionHandler(
    private val itemMediaService: ItemMediaService,
    private val mediaItemSender: MediaItemSender,
    private val messageFactory: MessageFactory,
    private val stateService: StateService,
    private val prefixes: TelegramCallbackPrefixes,
    private val telegramClient: TelegramClient,
) : TelegramUpdateHandler {
    private companion object {
        private val log = LoggerFactory.getLogger(ChooseMediaTypeActionHandler::class.java)
    }

    override fun canHandle(update: Update): Boolean =
        update.hasCallbackQuery() && update.callbackQuery.data?.startsWith(prefixes.mediaTypePrefix) == true

    override fun handle(update: Update): BotApiMethod<*> {
        val callback = update.callbackQuery
        telegramClient.execute(AnswerCallbackQuery(callback.id))
        val chatId = callback.message.chatId.toString()
        val userId = callback.from.id

        val type = MediaType.entries.firstOrNull { it.name == callback.data.removePrefix(prefixes.mediaTypePrefix) }
            ?: return messageFactory.createMessageWithItemManagementKeyboard(chatId, MessageText.SORRY)

        val items = try {
            itemMediaService.findByType(userId, type)
        } catch (e: Exception) {
            log.error("Failed to load media of type {} for user {}", type, userId, e)
            return messageFactory.createMessageWithItemManagementKeyboard(chatId, MessageText.SORRY)
        }

        if (items.isEmpty()) {
            return messageFactory.createMessageWithItemManagementKeyboard(chatId, MessageText.SORRY)
        }

        items.forEach { mediaItemSender.send(chatId, it) }

        resetState(userId)
        return messageFactory.createMessageWithItemManagementKeyboard(chatId, "Total quantity ${items.size}")
    }

    private fun resetState(userId: Long) {
        try {
            stateService.reset(userId)
        } catch (e: Exception) {
            log.error("Failed to reset state for user {}", userId, e)
        }
    }
}
