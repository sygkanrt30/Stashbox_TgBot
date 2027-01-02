package ru.yanin.stashbox.repository.item

import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.domain.item.MediaType
import java.util.*

@Repository
interface ItemRepository : JpaRepository<Item, UUID> {
    @EntityGraph(attributePaths = ["attachments"])
    @Query(
        """
        select item from Item item
        where item.section.id = :sectionId
          and item.contentType <> ru.yanin.stashbox.domain.item.ContentType.ARTICLE
          and exists (
            select attachment.id from ItemAttachment attachment
            where attachment.item = item and attachment.mediaType = :mediaType
        )
        order by item.createdAt, item.id
        """,
    )
    fun findItemsWithMediaType(
        @Param("sectionId") sectionId: UUID,
        @Param("mediaType") mediaType: MediaType,
    ): List<Item>

    @Query("select distinct i.contentType from Item i where i.section.id = :sectionId")
    fun findAllContentTypeSectionId(
        @Param("sectionId") sectionId: UUID,
    ): List<ContentType>

    fun findAllBySectionIdAndContentType(
        @Param("section_id") sectionId: UUID,
        contentType: ContentType,
    ): List<Item>

    @Modifying
    @Query("delete from Item i where i.id = :id")
    fun deleteItemById(
        @Param("id") id: UUID,
    ): Int
}
