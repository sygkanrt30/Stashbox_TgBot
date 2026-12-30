package ru.yanin.stashbox.service.item.attachment

import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.dto.MediaItemDto

interface ItemMediaService {
    fun findByType(userId: Long, mediaType: MediaType): List<MediaItemDto>
}
