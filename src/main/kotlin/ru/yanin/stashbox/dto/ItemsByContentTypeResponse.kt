package ru.yanin.stashbox.dto

data class ItemsByContentTypeResponse(
    val shouldSendMessageWithMediaType: Boolean,
    val withException: Boolean,
    val items: List<ItemTextContentTypeDto>,
)
