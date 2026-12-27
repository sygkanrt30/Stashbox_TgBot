package ru.yanin.stashbox.dto

data class ItemsByContentTypeResponse(
    val shouldSendMessageWithMediaType: Boolean = false,
    val isArticle: Boolean = false,
    val withException: Boolean = false,
    val items: List<ItemTextContentTypeDto> = emptyList(),
)
