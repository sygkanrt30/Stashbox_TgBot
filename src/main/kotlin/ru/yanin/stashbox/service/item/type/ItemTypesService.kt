package ru.yanin.stashbox.service.item.type

import ru.yanin.stashbox.domain.item.ContentType

interface ItemTypesService {
    fun getAllContentTypesExists(userId: Long): List<ContentType>
}
