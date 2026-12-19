package ru.yanin.stashbox.bot.handlers.action

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.item.ItemService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Component
class CancelActionHandler(
    private val stateService: StateService,
    private val telegramClient: TelegramClient,
    private val itemService: ItemService,
    private val messageFactory: MessageFactory,
) : TelegramUpdateHandler {
    companion object {
        private val log = LoggerFactory.getLogger(CancelActionHandler::class.java)
    }

    override fun canHandle(update: Update): Boolean =
        update.hasMessage() &&
            update.message.hasText() &&
            update.message.text.trim() == Action.CANCEL.txt

    override fun handle(update: Update): BotApiMethod<*>? {
        val message = update.message
        val chatId = message.chatId.toString()
        val userId = message.from.id

        val currentState = stateService.loadCurrentState(userId).currentAction

        if (currentState != State.IDLE) {
            stateService.reset(userId)
            if (currentState == State.ADD_INFORMATION) {
                itemService.resetBufferForUser(userId)
            }
        } else {
            log.debug("Invoke cancel on IDLE state")
        }

        if (currentState.isSectionManagement || currentState == State.IDLE) {
            telegramClient.execute(messageFactory.createCancelSuccessMessageInSectionManagementLevel(chatId))
            telegramClient.execute(messageFactory.createSelectSectionMessage(chatId, userId))
            return null
        }
        return messageFactory.createCancelSuccessMessageInItemManagementLevel(chatId)
    }
}
