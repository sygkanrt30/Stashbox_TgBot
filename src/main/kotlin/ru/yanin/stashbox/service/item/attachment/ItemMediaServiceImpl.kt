package ru.yanin.stashbox.service.item.attachment

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.dto.MediaAttachmentDto
import ru.yanin.stashbox.dto.MediaItemDto
import ru.yanin.stashbox.repository.item.ItemRepository
import ru.yanin.stashbox.service.section.CurrentSectionService

@Service
class ItemMediaServiceImpl(
    private val currentSectionService: CurrentSectionService,
    private val itemRepository: ItemRepository,
) : ItemMediaService {
    @Transactional(readOnly = true)
    override fun findByType(userId: Long, mediaType: MediaType): List<MediaItemDto> {
        val sectionId = currentSectionService.getCurrentSection(userId).id
        return itemRepository.findItemsWithMediaType(sectionId, mediaType).mapNotNull { item ->
            val attachments = item.attachments.sortedBy { it.position }.mapNotNull attachmentMap@{ attachment ->
                val fileId = attachment.telegramFileId?.takeIf { it.isNotBlank() } ?: return@attachmentMap null
                MediaAttachmentDto(attachment.mediaType, fileId)
            }
            if (attachments.isEmpty()) null else MediaItemDto(item.id, item.bodyText, attachments)
        }
    }
}
