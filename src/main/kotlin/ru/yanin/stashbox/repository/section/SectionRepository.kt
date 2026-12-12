package ru.yanin.stashbox.repository.section

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.yanin.stashbox.domain.Section
import java.util.UUID

@Repository
interface SectionRepository : JpaRepository<Section, UUID> {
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
