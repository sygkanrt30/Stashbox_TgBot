package ru.yanin.stashbox.service.item.type.strategy

import org.springframework.stereotype.Component
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse

@Component
class MediaContentTypeStrategy : ContentTypeStrategy {
    override fun supports(contentType: ContentType): Boolean = contentType in listOf(ContentType.MEDIA, ContentType.MIXED)

    override fun handle(contentType: ContentType, userId: Long): ItemsByContentTypeResponse =
        ItemsByContentTypeResponse(true, withException = false, items = emptyList())
}
