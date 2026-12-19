package ru.yanin.stashbox.bot.handlers.action.item

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.handlers.action.Action
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.item.ItemService
import ru.yanin.stashbox.service.item.scheduler.PendingItemScheduler

@Component
class SkipTitleForItemActionHandler(
    private val itemService: ItemService,
    private val pendingItemScheduler: PendingItemScheduler,
    private val messageFactory: MessageFactory,
) : TelegramUpdateHandler {
    companion object {
        private val log = LoggerFactory.getLogger(SkipTitleForItemActionHandler::class.java)
    }

    override fun canHandle(update: Update): Boolean =
        update.hasMessage() &&
            update.message.hasText() &&
            update.message.text.trim() == Action.SKIP_TITLE_FOR_ITEM.txt

    override fun handle(update: Update): BotApiMethod<*>? {
        val userId = update.message.from.id

        return try {
            val mediaGroupId = itemService.setDefaultTitle(userId)
            if (mediaGroupId == null) {
                if (!itemService.saveItemIfTitleAlreadyAdded(userId)) {
                    log.warn("Could not save pending item after skipping title; userId={}", userId)
                }
            } else {
                pendingItemScheduler.schedule(userId, mediaGroupId) {
                    if (!itemService.saveItemIfTitleAlreadyAdded(userId)) {
                        log.warn("Could not save pending album after skipping title; userId={}", userId)
                    }
                }
            }
            messageFactory.createMessageWithItemManagementKeyboard(
                update.message.chatId.toString(),
                MessageText.ITEM_SUCCESSFULLY_SAVED,
            )
        } catch (e: IllegalStateException) {
            log.debug("No pending item to skip title for userId={}", userId, e)
            messageFactory.createMessageWithItemManagementKeyboard(
                update.message.chatId.toString(),
                MessageText.SORRY,
            )
        }
    }
}
