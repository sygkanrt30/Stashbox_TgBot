package ru.yanin.stashbox.domain.item

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.JsonNodeFactory
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.proxy.HibernateProxy
import org.hibernate.type.SqlTypes
import ru.yanin.stashbox.domain.Section
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "saved_item")
class Item(
    @Id
    @Column(name = "id", nullable = false, length = 64)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    var id: UUID = UUID.randomUUID(),
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    var section: Section,
    @Column(name = "title", length = 255)
    var title: String? = null,
    @Enumerated(EnumType.STRING)
    @Column(name = "content_type", nullable = false, length = 16)
    var contentType: ContentType,
    @Column(name = "body_text")
    var bodyText: String? = null,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    var payload: JsonNode = JsonNodeFactory.instance.objectNode(),
    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
    @OneToMany(mappedBy = "item", cascade = [CascadeType.ALL], orphanRemoval = true)
    var attachments: MutableList<ItemAttachment> = mutableListOf(),
) {
    fun addAttachment(attachment: ItemAttachment) {
        attachments.add(attachment)
        attachment.item = this
    }

    fun removeAttachment(attachment: ItemAttachment) {
        attachments.remove(attachment)
        attachment.item = null
    }

    fun copyItem(): Item {
        val copy = Item(
            id = id,
            section = section,
            title = title,
            contentType = contentType,
            bodyText = bodyText,
            payload = payload.deepCopy(),
            createdAt = createdAt,
        )

        attachments.forEach { attachment ->
            copy.addAttachment(
                ItemAttachment(
                    position = attachment.position,
                    mediaType = attachment.mediaType,
                    telegramFileId = attachment.telegramFileId,
                    telegramFileUniqueId = attachment.telegramFileUniqueId,
                    storageKey = attachment.storageKey,
                    mediaGroupId = attachment.mediaGroupId,
                    fileName = attachment.fileName,
                    mimeType = attachment.mimeType,
                    fileSize = attachment.fileSize,
                    durationSeconds = attachment.durationSeconds,
                    width = attachment.width,
                    height = attachment.height,
                ),
            )
        }
        return copy
    }

    final override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null) return false
        val thisEffectiveClass = if (this is HibernateProxy) this.hibernateClass() else javaClass
        val otherEffectiveClass = if (other is HibernateProxy) other.hibernateClass() else other.javaClass
        if (thisEffectiveClass != otherEffectiveClass) return false
        other as Item
        return id == other.id
    }

    final override fun hashCode(): Int =
        if (this is HibernateProxy) this.hibernateClass().hashCode() else javaClass.hashCode()

    private fun HibernateProxy.hibernateClass() = hibernateLazyInitializer.persistentClass

    override fun toString(): String =
        "SavedItem(id=$id, title='$title', contentType=$contentType, createdAt=$createdAt)"
}
