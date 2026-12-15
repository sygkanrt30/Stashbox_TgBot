package ru.yanin.stashbox.service.item

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.service.item.buffer.PendingItemTitleBuffer

@Service
class ItemServiceImpl(
    private val buffer: PendingItemTitleBuffer,
    private val itemFactory: ItemFactory,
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
}
