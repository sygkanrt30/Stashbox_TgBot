package ru.yanin.stashbox.repository.item

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import java.util.*

@Repository
interface ItemRepository : JpaRepository<Item, UUID> {
    @Query("select distinct i.contentType from Item i where i.section.id = :sectionId")
    fun findAllContentTypeSectionId(
        @Param("sectionId") sectionId: UUID,
    ): List<ContentType>

    fun findAllBySectionIdAndContentType(
        @Param("section_id") sectionId: UUID,
        contentType: ContentType,
    ): List<Item>
}
