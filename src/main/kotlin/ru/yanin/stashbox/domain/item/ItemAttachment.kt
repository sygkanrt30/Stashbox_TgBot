package ru.yanin.stashbox.domain.item

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.proxy.HibernateProxy
import org.hibernate.type.SqlTypes
import java.util.UUID

@Entity
@Table(
    name = "item_attachment",
    uniqueConstraints = [
        UniqueConstraint(name = "unique_item_attachment_position", columnNames = ["item_id", "position"]),
        UniqueConstraint(name = "unique_telegram_file_unique_id", columnNames = ["telegram_file_unique_id"]),
    ],
)
class ItemAttachment(
    @Id
    @Column(name = "id", nullable = false, length = 64)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    var id: UUID = UUID.randomUUID(),
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    var item: Item? = null,
    @Column(name = "position", nullable = false)
    var position: Int,
    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", nullable = false, length = 20)
    var mediaType: MediaType,
    @Column(name = "telegram_file_id", columnDefinition = "text")
    var telegramFileId: String? = null,
    @Column(name = "telegram_file_unique_id", columnDefinition = "text")
    var telegramFileUniqueId: String? = null,
    @Column(name = "storage_key", columnDefinition = "text")
    var storageKey: String? = null,
    @Column(name = "media_group_id", columnDefinition = "text")
    var mediaGroupId: String? = null,
    @Column(name = "file_name", columnDefinition = "text")
    var fileName: String? = null,
    @Column(name = "mime_type", columnDefinition = "text")
    var mimeType: String? = null,
    @Column(name = "file_size")
    var fileSize: Long? = null,
    @Column(name = "duration_seconds")
    var durationSeconds: Int? = null,
    @Column(name = "width")
    var width: Int? = null,
    @Column(name = "height")
    var height: Int? = null,
) {
    final override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null) return false
        val thisEffectiveClass = if (this is HibernateProxy) this.hibernateClass() else javaClass
        val otherEffectiveClass = if (other is HibernateProxy) other.hibernateClass() else other.javaClass
        if (thisEffectiveClass != otherEffectiveClass) return false
        other as ItemAttachment
        return id == other.id
    }

    final override fun hashCode(): Int =
        if (this is HibernateProxy) this.hibernateClass().hashCode() else javaClass.hashCode()

    private fun HibernateProxy.hibernateClass() = hibernateLazyInitializer.persistentClass

    override fun toString(): String =
        "SavedItemAttachment(id=$id, position=$position, mediaType=$mediaType)"
}
