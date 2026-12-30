package ru.yanin.stashbox.service.item

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.repository.item.ItemRepository
import ru.yanin.stashbox.service.item.buffer.PendingItemTitleBuffer
import ru.yanin.stashbox.service.item.scheduler.PendingItemScheduler

@Service
class ItemCreationServiceImpl(
    private val buffer: PendingItemTitleBuffer,
    private val itemFactory: ItemFactory,
    private val itemRepository: ItemRepository,
    private val scheduler: PendingItemScheduler,
) : ItemCreationService {
    companion object {
        private val log = LoggerFactory.getLogger(ItemCreationServiceImpl::class.java)
    }

    override fun addItem(userId: Long, update: Update, onTitleRequired: () -> Unit): Boolean {
        val item = itemFactory.createFrom(userId, update)
        val isNewPendingItem = buffer.add(userId, item)
        val operation = if (isNewPendingItem) "created pending item" else "appended album message"
        log.debug(
            "{} for userId={}, contentType={}, incomingAttachmentCount={}",
            operation,
            userId,
            item.contentType,
            item.attachments.size,
        )
        update.message.mediaGroupId?.let { mediaGroupId ->
            scheduler.schedule(userId, mediaGroupId) {
                try {
                    if (buffer.hasPendingItem(userId) && !saveIfReady(userId)) {
                        onTitleRequired()
                    }
                } catch (e: Exception) {
                    log.error("Failed to process pending album for userId={}", userId, e)
                }
            }
        }
        return isNewPendingItem
    }

    @Transactional
    override fun setTitle(userId: Long, title: String): TitleCompletion =
        completeTitle(userId, buffer.setTitle(userId, title))

    @Transactional
    override fun skipTitle(userId: Long): TitleCompletion =
        completeTitle(userId, buffer.setDefaultTitle(userId))

    private fun completeTitle(userId: Long, mediaGroupId: String?): TitleCompletion {
        if (mediaGroupId == null) {
            return if (saveIfReady(userId)) TitleCompletion.SAVED else TitleCompletion.NOT_READY
        }

        scheduler.schedule(userId, mediaGroupId) {
            if (!saveIfReady(userId)) {
                log.debug("Could not save pending album after title completion; userId={}", userId)
            }
        }
        return TitleCompletion.WAITING_FOR_ALBUM
    }

    private fun saveIfReady(userId: Long): Boolean {
        val item = buffer.takeIfTitleSet(userId) ?: return false
        itemRepository.save(item)
        log.debug("Saved new item with id={}, title={} for user with id={}", item.id, item.title, userId)
        return true
    }

    override fun cancel(userId: Long) {
        buffer.resetForUser(userId)
    }
}
