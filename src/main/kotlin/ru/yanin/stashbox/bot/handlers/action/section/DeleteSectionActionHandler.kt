package ru.yanin.stashbox.bot.handlers.action.section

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
class DeleteSectionActionHandler(
    private val stateService: StateService,
    private val messageFactory: MessageFactory,
) : TelegramUpdateHandler {
    override fun canHandle(update: Update): Boolean =
        update.hasMessage() &&
            update.message.hasText() &&
            update.message.text.trim() == Action.DELETE_SECTION.txt

    override fun handle(update: Update): BotApiMethod<*>? {
        val message = update.message
        stateService.updateState(message.from.id, State.DELETE_SECTION)
        return messageFactory.createMessageWithCanselReplyKeyboard(
            message.chatId.toString(),
            MessageText.ENTER_SECTION_NAME.value,
        )
    }
}
