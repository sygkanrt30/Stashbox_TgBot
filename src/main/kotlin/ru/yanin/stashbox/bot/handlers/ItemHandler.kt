package ru.yanin.stashbox.bot.handlers

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.item.ItemService
import ru.yanin.stashbox.service.section.CurrentSectionService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Component
class ItemHandler(
    private val stateService: StateService,
    private val messageFactory: MessageFactory,
    private val currentSectionService: CurrentSectionService,
    private val telegramClient: TelegramClient,
    private val itemService: ItemService,
) : TelegramUpdateHandler {
    companion object {
        private val log = LoggerFactory.getLogger(ItemHandler::class.java)
    }

    override fun canHandle(update: Update): Boolean {
        if (!update.hasMessage()) return false

        val message = update.message

        if (message.hasText() && message.text.startsWith("/")) return false

        return message.hasText() ||
            message.hasPhoto() ||
            message.hasVideo() ||
            message.hasVoice() ||
            message.hasAudio() ||
            message.hasDocument() ||
            message.hasVideoNote()
    }

    override fun handle(update: Update): BotApiMethod<*>? {
        val message = update.message
        val chatId = message.chatId.toString()
        val userId = message.from.id

        val currentState = stateService.loadCurrentState(userId).currentAction
        val isIDLE = currentState == State.IDLE
        if (isIDLE) {
            try {
                currentSectionService.getCurrentSectionName(userId)
            } catch (e: IllegalStateException) {
                log.debug(e.message)
                telegramClient.execute(messageFactory.createCancelSuccessMessageInSectionManagementLevel(chatId))
                telegramClient.execute(messageFactory.createSelectSectionMessage(chatId, userId))
                return null
            }
        }
        try {
            val isNewPendingItem = itemService.addItemInBuffer(userId, update)
            if (isIDLE) {
                stateService.updateState(userId, State.ADD_INFORMATION)
            }
            if (!isNewPendingItem) return null
            return messageFactory.createEnterTitleItemManagementLevel(chatId)
        } catch (e: IllegalStateException) {
            log.debug("Error in ItemHandler - ${e.message}")
            return messageFactory.createMessageWithItemManagementKeyboard(chatId, MessageText.SORRY)
        }
    }
}
