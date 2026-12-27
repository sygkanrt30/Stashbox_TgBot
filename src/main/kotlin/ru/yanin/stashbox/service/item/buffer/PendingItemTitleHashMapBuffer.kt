package ru.yanin.stashbox.service.item.buffer

import org.springframework.stereotype.Component
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.service.item.DefaultTitleResolver
import ru.yanin.stashbox.service.item.util.LinksPayloadMapper
import ru.yanin.stashbox.service.item.util.MessageContentTypeResolver
import java.util.concurrent.ConcurrentHashMap

@Component
class PendingItemTitleHashMapBuffer(
    private val defaultTitleResolver: DefaultTitleResolver,
    private val contentTypeResolver: MessageContentTypeResolver,
    private val linksPayloadMapper: LinksPayloadMapper,
) : PendingItemTitleBuffer {
    private val buffer = ConcurrentHashMap<Long, Item>()

    override fun hasPendingItem(userId: Long): Boolean = buffer.containsKey(userId)

    override fun setTitle(userId: Long, title: String): String? {
        var mediaGroupId: String? = null
        buffer.compute(userId) { _, item ->
            val pendingItem = checkNotNull(item) {
                "Buffer for userId=$userId is empty"
            }
            pendingItem.title = title
            mediaGroupId = pendingItem.attachments.firstOrNull()?.mediaGroupId
            pendingItem
        }
        return mediaGroupId
    }

    override fun setDefaultTitle(userId: Long): String? {
        var mediaGroupId: String? = null
        buffer.compute(userId) { _, item ->
            val pendingItem = checkNotNull(item) {
                "Buffer for userId=$userId is empty"
            }
            if (pendingItem.title == null) {
                pendingItem.title = defaultTitleResolver.resolve(pendingItem)
            }
            mediaGroupId = pendingItem.attachments.firstOrNull()?.mediaGroupId
            pendingItem
        }
        return mediaGroupId
    }

    override fun takeIfTitleSet(userId: Long): Item? {
        var itemToTake: Item? = null
        buffer.computeIfPresent(userId) { _, item ->
            if (item.title != null) {
                itemToTake = item.copyItem()
                null
            } else {
                item
            }
        }
        return itemToTake
    }

    override fun resetForUser(userId: Long) {
        buffer.remove(userId)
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
                attachment.position = pendingItem.attachments.size + 1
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
        val links = pendingItem.bodyText?.let { linksPayloadMapper.linksFromPayload(pendingItem.payload, it) }.orEmpty()
        pendingItem.contentType = contentTypeResolver.resolve(
            pendingItem.bodyText,
            links,
            pendingItem.attachments.map { it.mediaType },
        )
    }
}
