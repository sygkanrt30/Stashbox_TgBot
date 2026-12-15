package ru.yanin.stashbox.service.section

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.yanin.stashbox.domain.CurrentSection
import ru.yanin.stashbox.repository.section.CurrentSectionRepository
import java.util.UUID

@Service
class CurrentSectionServiceImpl(
    private val currentSectionRepository: CurrentSectionRepository,
    private val sectionService: SectionService,
) : CurrentSectionService {
    @Transactional(readOnly = true)
    override fun getCurrentSectionName(userId: Long): String = getCurrentSectionOrTrow(userId).section?.title
        ?: throw IllegalStateException("User $userId has no current section selected")

    @Transactional(readOnly = true)
    override fun getCurrentSection(userId: Long) = getCurrentSectionOrTrow(userId).section
        ?: throw IllegalStateException("User $userId has no current section selected")

    @Transactional
    override fun setCurrentSection(userId: Long, sectionId: UUID): String {
        val currentSection = getCurrentSectionOrTrow(userId)
        val section = sectionService.findByIdAndUserId(sectionId, userId)
            ?: throw IllegalArgumentException("Section $sectionId not found for user $userId")

        currentSection.section = section
        currentSectionRepository.save(currentSection)
        return section.title
    }

    @Transactional
    override fun resetCurrentSection(userId: Long) {
        val currentSection: CurrentSection = getCurrentSectionOrTrow(userId)
        currentSection.section = null
        currentSectionRepository.save(currentSection)
    }

    private fun getCurrentSectionOrTrow(userId: Long): CurrentSection = currentSectionRepository.findById(userId)
        .orElseThrow { IllegalStateException("Current section for user $userId not found") }
}
