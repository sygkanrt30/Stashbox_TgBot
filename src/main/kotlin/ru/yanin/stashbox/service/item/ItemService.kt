package ru.yanin.stashbox.service.item

import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.TextItemDto

interface ItemService {
    fun findAllByContentType(contentType: ContentType, userId: Long): List<TextItemDto>

    fun deleteItem(chatId: Long, messageId: Int): Boolean
}
