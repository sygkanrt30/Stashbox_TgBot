package ru.yanin.stashbox.service.item.type

import ru.yanin.stashbox.domain.item.ContentType

interface ItemContentTypeService {
    fun getAllContentTypeExists(userId: Long): List<ContentType>
}
