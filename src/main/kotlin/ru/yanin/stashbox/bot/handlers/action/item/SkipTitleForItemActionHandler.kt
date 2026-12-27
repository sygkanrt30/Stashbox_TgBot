package ru.yanin.stashbox.bot.handlers.action.item

import org.postgresql.util.PSQLException
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.handlers.action.Action
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.excpetion.isTelegramFileUniqueConstraintException
import ru.yanin.stashbox.service.item.ItemCreationService
import ru.yanin.stashbox.service.item.TitleCompletion

@Component
class SkipTitleForItemActionHandler(
    private val itemService: ItemCreationService,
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
            if (itemService.skipTitle(userId) == TitleCompletion.NOT_READY) {
                log.warn("Could not save pending item after skipping title; userId={}", userId)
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
        } catch (e: DataIntegrityViolationException) {
            val cause = e.mostSpecificCause as? PSQLException
            if (isTelegramFileUniqueConstraintException(cause)) {
                log.debug("The same item has already in storage for userId={}", userId, e)
                messageFactory.createMessageWithItemManagementKeyboard(
                    update.message.chatId.toString(),
                    MessageText.SAME_ITEM,
                )
            } else {
                throw e
            }
        }
    }
}
