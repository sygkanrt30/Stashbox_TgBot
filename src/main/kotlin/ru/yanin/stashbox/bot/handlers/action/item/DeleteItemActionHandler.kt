package ru.yanin.stashbox.bot.handlers.action.item

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.handlers.action.Action
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Component
class DeleteItemActionHandler(
    private val stateService: StateService,
    private val messageFactory: MessageFactory,
) : TelegramUpdateHandler {
    override fun canHandle(update: Update): Boolean =
        update.hasMessage() &&
            update.message.hasText() &&
            update.message.text.trim() == Action.DELETE_ITEM.txt

    override fun handle(update: Update): BotApiMethod<*> {
        val message = update.message
        stateService.updateState(message.from.id, State.DELETE_ITEM)
        val chatId = message.chatId.toString()
        return messageFactory.createMessageWithCanselReplyKeyboard(
            chatId,
            MessageText.ENTER_TEXT_TO_SEARCH_OR_ANSWER_DOT_ON_ITEM.value,
        )
    }
}
