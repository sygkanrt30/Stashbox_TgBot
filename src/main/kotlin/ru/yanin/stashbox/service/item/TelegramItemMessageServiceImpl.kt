package ru.yanin.stashbox.service.item

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.yanin.stashbox.domain.item.TelegramItemMessage
import ru.yanin.stashbox.domain.item.TelegramItemMessageId
import ru.yanin.stashbox.repository.item.TelegramItemMessageRepository
import java.util.UUID

@Service
class TelegramItemMessageServiceImpl(
    private val repository: TelegramItemMessageRepository,
) : TelegramItemMessageService {
    @Transactional
    override fun create(chatId: Long, messageId: Int, itemId: UUID): TelegramItemMessage {
        repository.insertIfAbsent(chatId, messageId, itemId.toString())
        val mapping = repository.findById(TelegramItemMessageId(chatId, messageId)).orElseThrow()
        check(mapping.itemId == itemId) { "Telegram message is already linked to another item" }
        return mapping
    }

    @Transactional(readOnly = true)
    override fun find(chatId: Long, messageId: Int): TelegramItemMessage? =
        repository.findById(TelegramItemMessageId(chatId, messageId)).orElse(null)

    @Transactional
    override fun delete(chatId: Long, messageId: Int): Boolean =
        repository.deleteMapping(chatId, messageId) > 0
}
