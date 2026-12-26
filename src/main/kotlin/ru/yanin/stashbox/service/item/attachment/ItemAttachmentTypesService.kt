package ru.yanin.stashbox.service.item.attachment

import ru.yanin.stashbox.domain.item.MediaType

interface ItemAttachmentTypesService {
    fun getAllMediaTypesExists(userId: Long): List<MediaType>
}
