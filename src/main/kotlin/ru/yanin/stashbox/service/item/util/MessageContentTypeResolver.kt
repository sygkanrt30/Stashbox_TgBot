package ru.yanin.stashbox.service.item.util

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.MediaType

@Component
class MessageContentTypeResolver(
    @Value($$"${item.link.max-caption-length}") private val maxLinkCaptionLength: Int,
    @Value($$"${item.article.min-text-length}") private val minArticleTextLength: Int,
) {
    fun resolve(bodyText: String?, links: List<MessageLink>, mediaTypes: List<MediaType>): ContentType {
        if (mediaTypes.isNotEmpty()) {
            if (mediaTypes == listOf(MediaType.PHOTO) && isPhotoArticle(bodyText, links)) {
                return ContentType.ARTICLE
            }
            return ContentType.MEDIA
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

    private fun isPhotoArticle(bodyText: String?, links: List<MessageLink>): Boolean {
        if (bodyText.isNullOrBlank() || links.isEmpty()) return false
        val text = removeLinkLabels(bodyText, links)
        if (text.length < minArticleTextLength) return false
        val textWithLines = links.sortedByDescending(MessageLink::startOffset)
            .fold(bodyText) { textWithLinks, link ->
                textWithLinks.removeRange(link.startOffset, link.endOffsetExclusive)
            }
        return textWithLines.lineSequence()
            .map { it.trim() }
            .count { it.length >= MIN_PARAGRAPH_LENGTH } >= 2
    }

    private companion object {
        const val MIN_PARAGRAPH_LENGTH = 40
    }
}
