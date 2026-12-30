package ru.yanin.stashbox.service.item

import org.springframework.stereotype.Component
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.service.item.util.LinksPayloadMapper
import ru.yanin.stashbox.service.item.util.removeLinkLabels

@Component
class DefaultTitleResolver(
    private val linksPayloadMapper: LinksPayloadMapper,
) {
    fun resolve(item: Item): String {
        val bodyText = item.bodyText
        val titleSource = when (item.contentType) {
            ContentType.TEXT -> bodyText
            in ITEM_WITH_LINKS -> bodyText?.let {
                removeLinkLabels(
                    bodyText = it,
                    links = linksPayloadMapper.linksFromPayload(item.payload, it),
                )
            }
            ContentType.MEDIA ->
                bodyText.takeIf { item.hasOnlyPhotoOrVideoAttachments() }
            else -> null
        }

        return titleSource
            ?.lineSequence()
            ?.firstOrNull()
            ?.trim()
            ?.take(TITLE_MAX_LENGTH)
            .orEmpty()
    }

    private fun Item.hasOnlyPhotoOrVideoAttachments(): Boolean =
        attachments.isNotEmpty() && attachments.all { it.mediaType in PHOTO_VIDEO_TYPES }

    private companion object {
        val ITEM_WITH_LINKS = setOf(ContentType.LINK, ContentType.ARTICLE)
        val PHOTO_VIDEO_TYPES = setOf(MediaType.PHOTO, MediaType.VIDEO)
        const val TITLE_MAX_LENGTH = 255
    }
}
