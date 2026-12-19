package ru.yanin.stashbox.bot.handlers

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.item.ItemService
import ru.yanin.stashbox.service.item.scheduler.PendingItemScheduler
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
    private val pendingItemScheduler: PendingItemScheduler,
    @Value($$"${validation.title.lenght.max}") private val titleMaxLength: Int,
) : TelegramUpdateHandler {
    companion object {
        private val log = LoggerFactory.getLogger(ItemHandler::class.java)
    }

    override fun canHandle(update: Update): Boolean {
        if (!update.hasMessage()) return false

        val message = update.message

        if (message.hasText() && message.text.startsWith("/")) return false

        if (message.hasText() && message.text.length <= titleMaxLength) return false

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

        val isIdle = stateService.loadCurrentState(userId).currentAction == State.IDLE
        if (isIdle && !hasSelectedSection(userId, chatId)) return null

        try {
            return addItemAndRespond(update, isIdle)
        } catch (e: IllegalStateException) {
            log.debug("Error in ItemHandler - ${e.message}")
            return messageFactory.createMessageWithItemManagementKeyboard(chatId, MessageText.SORRY)
        }
    }

    private fun hasSelectedSection(userId: Long, chatId: String): Boolean =
        try {
            currentSectionService.getCurrentSectionName(userId)
            true
        } catch (e: IllegalStateException) {
            log.debug(e.message)
            telegramClient.execute(messageFactory.createCancelSuccessMessageInSectionManagementLevel(chatId))
            telegramClient.execute(messageFactory.createSelectSectionMessage(chatId, userId))
            false
        }

    private fun addItemAndRespond(update: Update, isIdle: Boolean): BotApiMethod<*>? {
        val message = update.message
        val chatId = message.chatId.toString()
        val userId = message.from.id

        val isNewPendingItem = itemService.addItemInBuffer(userId, update)
        updateStateWhenStartingFromIdle(userId, isIdle)

        val mediaGroupId = message.mediaGroupId
        if (mediaGroupId != null) {
            scheduleAlbumQuietTimer(userId, mediaGroupId, chatId)
            return null
        }

        return if (isNewPendingItem) {
            messageFactory.createEnterTitleItemManagementLevel(chatId)
        } else {
            null
        }
    }

    private fun updateStateWhenStartingFromIdle(userId: Long, isIdle: Boolean) {
        if (isIdle) {
            stateService.updateState(userId, State.ADD_INFORMATION)
        }
    }

    private fun scheduleAlbumQuietTimer(userId: Long, mediaGroupId: String, chatId: String) {
        pendingItemScheduler.schedule(userId, mediaGroupId) {
            try {
                val itemIsStillWaitingForTitle =
                    itemService.hasPendingItem(userId) && !itemService.saveItemIfTitleAlreadyAdded(userId)
                if (itemIsStillWaitingForTitle) {
                    telegramClient.execute(messageFactory.createEnterTitleItemManagementLevel(chatId))
                }
            } catch (e: Exception) {
                log.error("Failed to process pending album for userId={}", userId, e)
            }
        }
    }
}
