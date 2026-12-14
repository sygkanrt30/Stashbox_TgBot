package ru.yanin.stashbox.service.section

import java.util.UUID

interface CurrentSectionService {
    fun getCurrentSectionName(userId: Long): String

    fun setCurrentSection(userId: Long, sectionId: UUID): String

    fun resetCurrentSection(userId: Long)
}
