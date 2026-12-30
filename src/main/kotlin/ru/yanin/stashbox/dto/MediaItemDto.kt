package ru.yanin.stashbox.dto

import ru.yanin.stashbox.domain.item.MediaType
import java.util.UUID

data class MediaItemDto(
    val id: UUID,
    val caption: String?,
    val attachments: List<MediaAttachmentDto>,
)

data class MediaAttachmentDto(
    val mediaType: MediaType,
    val telegramFileId: String,
)
