package ru.yanin.stashbox.bot.handlers.action.item

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.item.ItemService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Component
class AnswerOnItemByDotActionHandler(
    private val stateService: StateService,
    private val messageFactory: MessageFactory,
    private val itemService: ItemService,
    @Value($$"${request.mapping.choose-item.char}") private val dot: String,
) : TelegramUpdateHandler {
    override fun canHandle(update: Update): Boolean =
        update.hasMessage() &&
            update.message.hasText() &&
            update.message.replyToMessage != null &&
            update.message.text.trim() == dot

    override fun handle(update: Update): BotApiMethod<*>? {
        val message = update.message
        val userId = message.from.id

        if (stateService.loadCurrentState(userId).currentAction != State.DELETE_ITEM) {
            return null
        }

        val chatId = message.chatId
        val itemMessageId = update.message.replyToMessage.messageId

        val isDeleted = try {
            itemService.deleteItem(chatId = chatId, messageId = itemMessageId)
        } catch (_: Exception) {
            return messageFactory.createMessageWithItemManagementKeyboard(chatId = chatId.toString(), MessageText.SORRY)
        }

        val answerText = if (isDeleted) {
            MessageText.ITEM_DELETED
        } else {
            MessageText.ITEM_DOESNT_DELETED
        }
        return messageFactory.createMessageWithItemManagementKeyboard(chatId = chatId.toString(), answerText)
    }
}
