package ru.yanin.stashbox.domain.item

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.proxy.HibernateProxy
import org.hibernate.type.SqlTypes
import java.util.*

@Embeddable
data class TelegramItemMessageId(
    @Column(name = "chat_id", nullable = false)
    var chatId: Long,
    @Column(name = "message_id", nullable = false)
    var messageId: Int,
)

@Entity
@Table(name = "telegram_item_message")
class TelegramItemMessage(
    @EmbeddedId
    var id: TelegramItemMessageId,
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "item_id", nullable = false, length = 64)
    var itemId: UUID,
) {
    final override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null) return false
        val oEffectiveClass =
            if (other is HibernateProxy) other.hibernateLazyInitializer.persistentClass else other.javaClass
        val thisEffectiveClass =
            if (this is HibernateProxy) this.hibernateLazyInitializer.persistentClass else this.javaClass
        if (thisEffectiveClass != oEffectiveClass) return false
        other as TelegramItemMessage

        return id == other.id
    }

    final override fun hashCode(): Int = Objects.hash(id)

    override fun toString(): String = "TelegramItemMessage(id=$id, itemId=$itemId)"
}
