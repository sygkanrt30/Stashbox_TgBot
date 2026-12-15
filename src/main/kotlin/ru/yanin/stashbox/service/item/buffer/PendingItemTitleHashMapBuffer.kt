package ru.yanin.stashbox.service.item.buffer

import org.springframework.stereotype.Component
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import java.util.concurrent.ConcurrentHashMap

@Component
class PendingItemTitleHashMapBuffer : PendingItemTitleBuffer {
    private val buffer = ConcurrentHashMap<Long, Item>()

    override fun remove(userId: Long): Item {
        val item = buffer.remove(userId)
        checkNotNull(item) {
            "Buffer for userId=$userId is empty"
        }
        return item.copyItem()
    }

    override fun add(userId: Long, item: Item): Boolean {
        var created = false
        buffer.compute(userId) { _, existing ->
            if (existing == null) {
                created = true
                item
            } else {
                appendAlbumItem(userId, existing, item)
                existing
            }
        }
        return created
    }

    private fun appendAlbumItem(userId: Long, pendingItem: Item, incomingItem: Item) {
        ensureSameAlbum(userId, pendingItem, incomingItem)
        appendNewAttachments(pendingItem, incomingItem)
        copyCaptionIfMissing(pendingItem, incomingItem)
        updateContentType(pendingItem)
    }

    private fun ensureSameAlbum(userId: Long, pendingItem: Item, incomingItem: Item) {
        val pendingGroupId = pendingItem.attachments.firstOrNull()?.mediaGroupId
        val incomingGroupId = incomingItem.attachments.firstOrNull()?.mediaGroupId
        check(pendingGroupId != null && pendingGroupId == incomingGroupId) {
            "Item for userId=$userId is already in the buffer"
        }
    }

    private fun appendNewAttachments(pendingItem: Item, incomingItem: Item) {
        incomingItem.attachments.forEach { attachment ->
            if (!pendingItem.hasAttachment(attachment.telegramFileUniqueId)) {
                attachment.position = pendingItem.attachments.size
                pendingItem.addAttachment(attachment)
            }
        }
    }

    private fun Item.hasAttachment(fileUniqueId: String?): Boolean = fileUniqueId != null &&
        attachments.any {
            it.telegramFileUniqueId == fileUniqueId
        }

    private fun copyCaptionIfMissing(pendingItem: Item, incomingItem: Item) {
        if (pendingItem.bodyText.isNullOrBlank() && !incomingItem.bodyText.isNullOrBlank()) {
            pendingItem.bodyText = incomingItem.bodyText
            pendingItem.payload = incomingItem.payload.deepCopy()
        }
    }

    private fun updateContentType(pendingItem: Item) {
        pendingItem.contentType = if (pendingItem.bodyText.isNullOrBlank()) {
            ContentType.MEDIA
        } else {
            ContentType.MIXED
        }
    }
}
