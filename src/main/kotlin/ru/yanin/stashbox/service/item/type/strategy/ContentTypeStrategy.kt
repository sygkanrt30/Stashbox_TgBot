package ru.yanin.stashbox.service.item.type.strategy

import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse

interface ContentTypeStrategy {
    fun supports(contentType: ContentType): Boolean

    fun handle(contentType: ContentType, userId: Long): ItemsByContentTypeResponse
}
