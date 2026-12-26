package ru.yanin.stashbox.service.item.type

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.repository.item.ItemRepository
import ru.yanin.stashbox.service.section.CurrentSectionService

@Tag("unit")
class ItemTypeServiceImplTest {
    private lateinit var itemRepository: ItemRepository
    private lateinit var currentSectionService: CurrentSectionService
    private lateinit var service: ItemTypeServiceImpl

    @BeforeEach
    fun setUp() {
        itemRepository = mock(ItemRepository::class.java)
        currentSectionService = mock(CurrentSectionService::class.java)
        service = ItemTypeServiceImpl(itemRepository, currentSectionService)
    }

    @Test
    fun `returns content types of the current section`() {
        val section = createSection()
        val types = listOf(ContentType.TEXT, ContentType.LINK)
        `when`(currentSectionService.getCurrentSection(USER_ID)).thenReturn(section)
        `when`(itemRepository.findAllContentTypeSectionId(section.id)).thenReturn(types)

        val result = service.getAllContentTypesExists(USER_ID)

        assertThat(result).isEqualTo(types)
        verify(currentSectionService).getCurrentSection(USER_ID)
        verify(itemRepository).findAllContentTypeSectionId(section.id)
        verifyNoMoreInteractions(currentSectionService, itemRepository)
    }

    @Test
    fun `returns empty list when current section has no items`() {
        val section = createSection()
        `when`(currentSectionService.getCurrentSection(USER_ID)).thenReturn(section)
        `when`(itemRepository.findAllContentTypeSectionId(section.id)).thenReturn(emptyList())

        val result = service.getAllContentTypesExists(USER_ID)

        assertThat(result).isEmpty()
        verify(currentSectionService).getCurrentSection(USER_ID)
        verify(itemRepository).findAllContentTypeSectionId(section.id)
        verifyNoMoreInteractions(currentSectionService, itemRepository)
    }

    @Test
    fun `returns empty list without querying items when current section cannot be found`() {
        `when`(currentSectionService.getCurrentSection(USER_ID)).thenThrow(IllegalStateException("No current section"))

        val result = service.getAllContentTypesExists(USER_ID)

        assertThat(result).isEmpty()
        verify(currentSectionService).getCurrentSection(USER_ID)
        verifyNoInteractions(itemRepository)
        verifyNoMoreInteractions(currentSectionService)
    }

    private fun createSection(): Section = Section(
        title = "Inbox",
        user = User(id = USER_ID, username = "user$USER_ID", languageCode = "en"),
    )

    private companion object {
        const val USER_ID = 42L
    }
}
