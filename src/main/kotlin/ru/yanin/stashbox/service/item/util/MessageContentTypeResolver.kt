package ru.yanin.stashbox.service.item.util

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import ru.yanin.stashbox.domain.item.ContentType

@Component
class MessageContentTypeResolver(
    @Value($$"${item.link.max-caption-length}") private val maxLinkCaptionLength: Int,
) {
    fun resolve(bodyText: String?, links: List<MessageLink>, hasAttachments: Boolean): ContentType {
        if (hasAttachments) {
            return if (bodyText.isNullOrBlank()) ContentType.MEDIA else ContentType.MIXED
        }

        if (bodyText.isNullOrBlank()) {
            throw IllegalArgumentException("Message does not contain text or supported media")
        }

        if (links.isEmpty()) return ContentType.TEXT
        val linkedText = removeLinkLabels(bodyText, links)

        return if (linkedText.length <= maxLinkCaptionLength) {
            ContentType.LINK
        } else {
            ContentType.ARTICLE
        }
    }
}
