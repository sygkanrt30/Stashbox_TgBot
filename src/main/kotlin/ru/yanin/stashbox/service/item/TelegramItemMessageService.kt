package ru.yanin.stashbox.service.item

import ru.yanin.stashbox.domain.item.TelegramItemMessage
import java.util.UUID

interface TelegramItemMessageService {
    fun create(chatId: Long, messageId: Int, itemId: UUID): TelegramItemMessage

    fun find(chatId: Long, messageId: Int): TelegramItemMessage?

    fun delete(chatId: Long, messageId: Int): Boolean
}
