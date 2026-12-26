package ru.yanin.stashbox.repository.item

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.yanin.stashbox.domain.item.ItemAttachment
import ru.yanin.stashbox.domain.item.MediaType
import java.util.UUID

@Repository
interface ItemAttachmentRepository : JpaRepository<ItemAttachment, UUID> {
    @Query(
        """
        SELECT DISTINCT ia.media_type
        FROM item_attachment AS ia
        JOIN item i ON ia.item_id = i.id
        WHERE i.section_id = :section_id
    """,
        nativeQuery = true,
    )
    fun findAllMediaTypeSectionId(
        @Param("section_id") sectionId: String,
    ): List<MediaType>
}
