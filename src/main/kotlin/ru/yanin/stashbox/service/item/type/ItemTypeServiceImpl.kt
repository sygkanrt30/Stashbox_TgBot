package ru.yanin.stashbox.service.item.type

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.repository.item.ItemRepository
import ru.yanin.stashbox.service.section.CurrentSectionService

@Service
class ItemTypeServiceImpl(
    private val itemRepository: ItemRepository,
    private val currentSectionService: CurrentSectionService,
) : ItemContentTypeService {
    private companion object {
        private val log = LoggerFactory.getLogger(ItemTypeServiceImpl::class.java)
    }

    @Transactional(readOnly = true)
    override fun getAllContentTypeExists(userId: Long): List<ContentType> {
        val currentSection = try {
            currentSectionService.getCurrentSection(userId)
        } catch (e: IllegalStateException) {
            log.error("Can't find current section", e)
            return emptyList()
        }

        return itemRepository.findAllContentTypeSectionId(currentSection.id)
    }
}
