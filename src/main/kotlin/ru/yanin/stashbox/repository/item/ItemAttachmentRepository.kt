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
        select distinct attachment.mediaType
        from ItemAttachment attachment
        join attachment.item item
        where item.section.id = :sectionId
          and item.contentType <> ru.yanin.stashbox.domain.item.ContentType.ARTICLE
    """,
    )
    fun findAllMediaTypeSectionId(
        @Param("sectionId") sectionId: UUID,
    ): List<MediaType>
}
