package ru.yanin.stashbox.service.section

import ru.yanin.stashbox.domain.Section
import java.util.*

interface SectionService {
    fun loadAllSectionsByUserId(userId: Long): Map<String, UUID>

    fun findByIdAndUserId(sectionId: UUID, userId: Long): Section?

    fun createSection(userId: Long, title: String)

    fun deleteSection(userId: Long, title: String): Boolean

    fun deleteAllSections(userId: Long)
}
