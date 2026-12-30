package ru.yanin.stashbox.dto

import java.util.UUID

data class TextItemDto(
    val id: UUID,
    val sectionId: UUID,
    val text: String,
    val telegramFileId: String = "",
)
