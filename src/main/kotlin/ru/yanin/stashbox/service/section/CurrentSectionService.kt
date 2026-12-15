package ru.yanin.stashbox.service.section

import ru.yanin.stashbox.domain.Section
import java.util.UUID

interface CurrentSectionService {
    fun getCurrentSectionName(userId: Long): String

    fun getCurrentSection(userId: Long): Section

    fun setCurrentSection(userId: Long, sectionId: UUID): String

    fun resetCurrentSection(userId: Long)
}
