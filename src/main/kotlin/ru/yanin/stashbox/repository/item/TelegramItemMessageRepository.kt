package ru.yanin.stashbox.repository.item

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.yanin.stashbox.domain.item.TelegramItemMessage
import ru.yanin.stashbox.domain.item.TelegramItemMessageId

@Repository
interface TelegramItemMessageRepository : JpaRepository<TelegramItemMessage, TelegramItemMessageId> {
    @Modifying
    @Query(
        value = """
            INSERT INTO telegram_item_message (chat_id, message_id, item_id)
            VALUES (:chatId, :messageId, :itemId)
            ON CONFLICT (chat_id, message_id) DO NOTHING 
        """,
        nativeQuery = true,
    )
    fun insertIfAbsent(
        @Param("chatId") chatId: Long,
        @Param("messageId") messageId: Int,
        @Param("itemId") itemId: String,
    ): Int

    @Modifying
    @Query("delete from TelegramItemMessage m where m.id.chatId = :chatId and m.id.messageId = :messageId")
    fun deleteMapping(
        @Param("chatId") chatId: Long,
        @Param("messageId") messageId: Int,
    ): Int
}
