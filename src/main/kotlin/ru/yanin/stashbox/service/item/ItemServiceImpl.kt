package ru.yanin.stashbox.service.item

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.dto.ItemTextContentTypeDto
import ru.yanin.stashbox.repository.item.ItemRepository
import ru.yanin.stashbox.service.section.CurrentSectionService

@Service
class ItemServiceImpl(
    private val itemRepository: ItemRepository,
    private val currentSectionService: CurrentSectionService,
) : ItemService {
    @Transactional
    override fun findAllByContentType(contentType: ContentType, userId: Long): List<ItemTextContentTypeDto> {
        val currentSection = currentSectionService.getCurrentSection(userId)
        return itemRepository.findAllBySectionIdAndContentType(
            contentType = contentType,
            sectionId = currentSection.id,
        ).map { item ->
            val photoId = if (contentType == ContentType.ARTICLE) {
                item.attachments.firstOrNull { it.mediaType == MediaType.PHOTO }?.telegramFileId
            } else {
                null
            }
            ItemTextContentTypeDto(
                id = item.id,
                text = item.bodyText.orEmpty(),
                sectionId = currentSection.id,
                telegramFileId = photoId.orEmpty(),
            )
        }
    }
}
