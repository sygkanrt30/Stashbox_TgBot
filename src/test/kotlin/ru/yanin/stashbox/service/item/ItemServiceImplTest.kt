package ru.yanin.stashbox.service.item

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.dto.ItemTextContentTypeDto
import ru.yanin.stashbox.repository.item.ItemRepository
import ru.yanin.stashbox.service.section.CurrentSectionService
import java.util.UUID

@Tag("unit")
class ItemServiceImplTest {
    private lateinit var itemRepository: ItemRepository
    private lateinit var currentSectionService: CurrentSectionService
    private lateinit var service: ItemServiceImpl

    @BeforeEach
    fun setUp() {
        itemRepository = mock(ItemRepository::class.java)
        currentSectionService = mock(CurrentSectionService::class.java)
        service = ItemServiceImpl(itemRepository, currentSectionService)
    }

    @Test
    fun `maps items from current section to text DTOs`() {
        val section = createSection()
        val first = Item(section = section, contentType = ContentType.TEXT, bodyText = "First")
        val second = Item(section = section, contentType = ContentType.TEXT, bodyText = "Second")
        `when`(currentSectionService.getCurrentSection(USER_ID)).thenReturn(section)
        `when`(itemRepository.findAllBySectionIdAndContentType(section.id, ContentType.TEXT))
            .thenReturn(listOf(first, second))

        val result = service.findAllByContentType(ContentType.TEXT, USER_ID)

        assertThat(result).containsExactly(
            ItemTextContentTypeDto(first.id, section.id, "First"),
            ItemTextContentTypeDto(second.id, section.id, "Second"),
        )
        verify(currentSectionService).getCurrentSection(USER_ID)
        verify(itemRepository).findAllBySectionIdAndContentType(section.id, ContentType.TEXT)
        verifyNoMoreInteractions(currentSectionService, itemRepository)
    }

    @Test
    fun `propagates failure to find current section without querying items`() {
        val failure = IllegalStateException("No current section")
        `when`(currentSectionService.getCurrentSection(USER_ID)).thenThrow(failure)

        assertThatThrownBy { service.findAllByContentType(ContentType.TEXT, USER_ID) }
            .isSameAs(failure)

        verify(currentSectionService).getCurrentSection(USER_ID)
        verifyNoInteractions(itemRepository)
    }

    private fun createSection(): Section = Section(
        id = SECTION_ID,
        title = "Inbox",
        user = User(id = USER_ID, username = "user$USER_ID", languageCode = "en"),
    )

    private companion object {
        const val USER_ID = 42L
        val SECTION_ID: UUID = UUID.fromString("a9b08a4d-ea43-4482-bc95-4634b26519ae")
    }
}
