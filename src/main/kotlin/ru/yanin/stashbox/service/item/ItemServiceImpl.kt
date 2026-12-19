package ru.yanin.stashbox.service.item

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.repository.item.ItemRepository
import ru.yanin.stashbox.service.item.buffer.PendingItemTitleBuffer

@Service
class ItemServiceImpl(
    private val buffer: PendingItemTitleBuffer,
    private val itemFactory: ItemFactory,
    private val itemRepository: ItemRepository,
) : ItemService {
    companion object {
        private val log = LoggerFactory.getLogger(ItemServiceImpl::class.java)
    }

    override fun addItemInBuffer(userId: Long, update: Update): Boolean {
        val item = itemFactory.createFrom(userId, update)
        val isNewPendingItem = buffer.add(userId, item)
        val operation = if (isNewPendingItem) {
            "created pending item"
        } else {
            "appended album message"
        }
        log.debug(
            "{} for userId={}, contentType={}, incomingAttachmentCount={}",
            operation,
            userId,
            item.contentType,
            item.attachments.size,
        )
        return isNewPendingItem
    }

    override fun hasPendingItem(userId: Long): Boolean = buffer.hasPendingItem(userId)

    override fun setTitle(userId: Long, title: String): String? = buffer.setTitle(userId, title)

    override fun setDefaultTitle(userId: Long): String? = buffer.setDefaultTitle(userId)

    @Transactional
    override fun saveItemIfTitleAlreadyAdded(userId: Long): Boolean {
        val item = buffer.takeIfTitleSet(userId) ?: return false

        itemRepository.save(item)
        log.debug("Saved new item with id={}, title={} for user with id={}", item.id, item.title, userId)
        return true
    }

    override fun resetBufferForUser(userId: Long) {
        buffer.resetForUser(userId)
    }
}
