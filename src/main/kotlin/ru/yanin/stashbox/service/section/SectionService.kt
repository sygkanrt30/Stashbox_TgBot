package ru.yanin.stashbox.service.section

import kotlin.uuid.Uuid

interface SectionService {
    fun loadAllSectionsByUserId(userId: Long): Map<String, Uuid>
}
