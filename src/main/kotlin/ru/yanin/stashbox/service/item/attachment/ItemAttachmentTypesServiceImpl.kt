package ru.yanin.stashbox.service.item.attachment

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.repository.item.ItemAttachmentRepository
import ru.yanin.stashbox.service.item.type.ItemTypeServiceImpl
import ru.yanin.stashbox.service.section.CurrentSectionService

@Service
class ItemAttachmentTypesServiceImpl(
    private val currentSectionService: CurrentSectionService,
    private val itemAttachmentRepository: ItemAttachmentRepository,
) : ItemAttachmentTypesService {
    private companion object {
        private val log = LoggerFactory.getLogger(ItemTypeServiceImpl::class.java)
    }

    @Transactional(readOnly = true)
    override fun getAllMediaTypesExists(userId: Long): List<MediaType> {
        val currentSection = try {
            currentSectionService.getCurrentSection(userId)
        } catch (e: IllegalStateException) {
            log.error("Can't find current section", e)
            return emptyList()
        }
        return itemAttachmentRepository.findAllMediaTypeSectionId(currentSection.id.toString())
    }
}
