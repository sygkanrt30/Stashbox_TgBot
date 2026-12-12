package ru.yanin.stashbox.service.section

import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.excpetion.SectionNameMustBeUniqueForUserException
import ru.yanin.stashbox.repository.section.SectionRepository
import ru.yanin.stashbox.service.user.UserService
import java.util.*

@Service
class SectionServiceImpl(
    private val sectionRepository: SectionRepository,
    private val userService: UserService,
) : SectionService {
    companion object {
        private val log = LoggerFactory.getLogger(SectionServiceImpl::class.java)
    }

    override fun loadAllSectionsByUserId(userId: Long): Map<String, UUID> = sectionRepository.findAllByUserId(userId)
        .associate { section -> section.title to section.id }

    override fun findByIdAndUserId(sectionId: UUID, userId: Long): Section? = sectionRepository.findById(sectionId)
        .orElse(null)
        ?.takeIf { it.user.id == userId }

    @Transactional
    override fun createSection(userId: Long, title: String) {
        try {
            val section = Section(user = userService.findById(userId)!!, title = title)
            sectionRepository.saveAndFlush(section)
            log.debug("Created new section $title")
        } catch (e: DataIntegrityViolationException) {
            log.error("Error creating new section because of constraint", e)
            throw SectionNameMustBeUniqueForUserException("Section with name $title already exists", e)
        }
    }

    @Transactional
    // todo truncate all content in section before delete section
    override fun deleteSection(userId: Long, title: String): Boolean {
        val rowAffected = sectionRepository.deleteSectionByTitleAndUserId(title, userId)
        return rowAffected > 0
    }

    @Transactional
    // todo truncate all content in section before delete section
    override fun deleteAllSections(userId: Long) {
        sectionRepository.deleteAllByUserId(userId)
        log.debug("Deleted all sections for user $userId")
    }
}
