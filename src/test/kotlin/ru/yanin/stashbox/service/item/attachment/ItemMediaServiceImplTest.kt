package ru.yanin.stashbox.service.item.attachment

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.domain.item.ItemAttachment
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.dto.MediaAttachmentDto
import ru.yanin.stashbox.dto.MediaItemDto
import ru.yanin.stashbox.repository.item.ItemRepository
import ru.yanin.stashbox.service.section.CurrentSectionService

@Tag("unit")
class ItemMediaServiceImplTest {
    private val sections = mock(CurrentSectionService::class.java)
    private val repository = mock(ItemRepository::class.java)
    private val service = ItemMediaServiceImpl(sections, repository)

    @Test
    fun `returns file ids and captions from current section and skips missing ids`() {
        val section = Section(title = "Inbox", user = User(id = 1, username = "user", languageCode = "en"))
        val item = Item(section = section, contentType = ContentType.MEDIA, bodyText = "Caption")
        item.addAttachment(ItemAttachment(position = 2, mediaType = MediaType.VIDEO, telegramFileId = "video"))
        item.addAttachment(ItemAttachment(position = 1, mediaType = MediaType.PHOTO, telegramFileId = "file"))
        item.addAttachment(ItemAttachment(position = 3, mediaType = MediaType.PHOTO))
        `when`(sections.getCurrentSection(1)).thenReturn(section)
        `when`(repository.findItemsWithMediaType(section.id, MediaType.PHOTO))
            .thenReturn(listOf(item))

        assertThat(service.findByType(1, MediaType.PHOTO))
            .containsExactly(
                MediaItemDto(
                    item.id,
                    "Caption",
                    listOf(MediaAttachmentDto(MediaType.PHOTO, "file"), MediaAttachmentDto(MediaType.VIDEO, "video")),
                ),
            )
        verify(repository).findItemsWithMediaType(section.id, MediaType.PHOTO)
    }
}
