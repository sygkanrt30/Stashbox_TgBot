package ru.yanin.stashbox.service.item.type.strategy

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse
import ru.yanin.stashbox.service.item.ItemService

@Component
class TextContentTypeStrategy(
    private val itemService: ItemService,
) : ContentTypeStrategy {
    private companion object {
        private val log = LoggerFactory.getLogger(TextContentTypeStrategy::class.java)
    }

    override fun supports(contentType: ContentType): Boolean = contentType !in listOf(ContentType.MEDIA, ContentType.MIXED)

    override fun handle(contentType: ContentType, userId: Long): ItemsByContentTypeResponse {
        val items = try {
            itemService.findAllByContentType(contentType, userId)
        } catch (e: Exception) {
            log.error("Error during getting items by $contentType for user with id=$userId", e)
            return ItemsByContentTypeResponse(
                shouldSendMessageWithMediaType = false,
                withException = true,
                items = emptyList(),
            )
        }
        return ItemsByContentTypeResponse(shouldSendMessageWithMediaType = false, withException = false, items = items)
    }
}
