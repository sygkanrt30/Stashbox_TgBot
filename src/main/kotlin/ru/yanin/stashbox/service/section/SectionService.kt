package ru.yanin.stashbox.service.section

import java.util.*

interface SectionService {
    fun loadAllSectionsByUserId(userId: Long): Map<String, UUID>

    fun createSection(userId: Long, title: String)

    fun deleteSection(userId: Long, title: String): Boolean

    fun deleteAllSections(userId: Long)
}
