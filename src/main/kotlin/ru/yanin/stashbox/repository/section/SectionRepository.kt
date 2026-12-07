package ru.yanin.stashbox.repository.section

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.yanin.stashbox.domain.Section
import kotlin.uuid.Uuid

@Repository
interface SectionRepository : JpaRepository<Section, Uuid> {
    fun findAllByUserId(userId: Long): MutableSet<Section>

    @Modifying
    fun deleteSectionByTitleAndUserId(
        @Param("title") title: String,
        @Param("user_id") userId: Long,
    ): Int

    @Modifying
    fun deleteAllByUserId(
        @Param("user_id") userId: Long,
    )
}
