package ru.yanin.stashbox.bot.handlers.action.item

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.handlers.action.Action
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Component
class GetAllByTypeActionHandler(
    private val stateService: StateService,
    private val messageFactory: MessageFactory,
    private val telegramClient: TelegramClient,
) : TelegramUpdateHandler {
    override fun canHandle(update: Update): Boolean =
        update.hasMessage() &&
            update.message.hasText() &&
            update.message.text.trim() == Action.GET_ITEMS_BY_TYPE.txt

    override fun handle(update: Update): BotApiMethod<*> {
        val message = update.message
        stateService.updateState(message.from.id, State.GET_ITEMS_BY_TYPE)
        val chatId = message.chatId.toString()
        telegramClient.execute(
            messageFactory.createMessageWithCanselReplyKeyboard(
                chatId,
                MessageText.CHOOSE_CONTENT_TYPE.value,
            ),
        )
        return messageFactory.createChooseContentTypeMessage(chatId, message.from.id)
    }
}
