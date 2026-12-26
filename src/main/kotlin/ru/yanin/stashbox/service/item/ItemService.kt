package ru.yanin.stashbox.service.item

import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemTextContentTypeDto

interface ItemService {
    fun findAllByContentType(contentType: ContentType, userId: Long): List<ItemTextContentTypeDto>
}
