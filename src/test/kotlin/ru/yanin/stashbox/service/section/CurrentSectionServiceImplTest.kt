package ru.yanin.stashbox.service.section

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import ru.yanin.stashbox.domain.CurrentSection
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.repository.section.CurrentSectionRepository
import java.util.Optional
import java.util.UUID

@Tag("unit")
class CurrentSectionServiceImplTest {
    private lateinit var currentSectionRepository: CurrentSectionRepository
    private lateinit var sectionService: SectionService
    private lateinit var service: CurrentSectionServiceImpl

    @BeforeEach
    fun setUp() {
        currentSectionRepository = mock(CurrentSectionRepository::class.java)
        sectionService = mock(SectionService::class.java)
        service = CurrentSectionServiceImpl(currentSectionRepository, sectionService)
    }

    @Test
    fun `getCurrentSection returns selected section title`() {
        val section = createSection()
        val currentSection = createCurrentSection(section)
        `when`(currentSectionRepository.findById(USER_ID)).thenReturn(Optional.of(currentSection))

        val result = service.getCurrentSectionName(USER_ID)

        assertThat(result).isEqualTo(SECTION_TITLE)
        verify(currentSectionRepository).findById(USER_ID)
        verifyNoMoreInteractions(currentSectionRepository, sectionService)
    }

    @Test
    fun `getCurrentSection throws when user has no current section record`() {
        `when`(currentSectionRepository.findById(USER_ID)).thenReturn(Optional.empty())

        assertThatThrownBy { service.getCurrentSectionName(USER_ID) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessage("Current section for user $USER_ID not found")
        verify(currentSectionRepository).findById(USER_ID)
        verifyNoMoreInteractions(currentSectionRepository, sectionService)
    }

    @Test
    fun `getCurrentSection throws when no section is selected`() {
        val currentSection = createCurrentSection()
        `when`(currentSectionRepository.findById(USER_ID)).thenReturn(Optional.of(currentSection))

        assertThatThrownBy { service.getCurrentSectionName(USER_ID) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessage("User $USER_ID has no current section selected")
        verify(currentSectionRepository).findById(USER_ID)
        verifyNoMoreInteractions(currentSectionRepository, sectionService)
    }

    @Test
    fun `setCurrentSection assigns section and returns its title`() {
        val section = createSection()
        val currentSection = createCurrentSection()
        `when`(currentSectionRepository.findById(USER_ID)).thenReturn(Optional.of(currentSection))
        `when`(sectionService.findByIdAndUserId(SECTION_ID, USER_ID)).thenReturn(section)

        val result = service.setCurrentSection(USER_ID, SECTION_ID)

        assertThat(result).isEqualTo(SECTION_TITLE)
        assertThat(currentSection.section).isEqualTo(section)
        verify(currentSectionRepository).findById(USER_ID)
        verify(sectionService).findByIdAndUserId(SECTION_ID, USER_ID)
        verify(currentSectionRepository).save(currentSection)
        verifyNoMoreInteractions(currentSectionRepository, sectionService)
    }

    @Test
    fun `setCurrentSection throws when current section record is missing`() {
        `when`(currentSectionRepository.findById(USER_ID)).thenReturn(Optional.empty())

        assertThatThrownBy { service.setCurrentSection(USER_ID, SECTION_ID) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessage("Current section for user $USER_ID not found")
        verify(currentSectionRepository).findById(USER_ID)
        verifyNoMoreInteractions(currentSectionRepository, sectionService)
    }

    @Test
    fun `setCurrentSection throws when section does not exist`() {
        `when`(currentSectionRepository.findById(USER_ID)).thenReturn(Optional.of(createCurrentSection()))
        `when`(sectionService.findByIdAndUserId(SECTION_ID, USER_ID)).thenReturn(null)

        assertThatThrownBy { service.setCurrentSection(USER_ID, SECTION_ID) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("Section $SECTION_ID not found for user $USER_ID")
        verify(currentSectionRepository).findById(USER_ID)
        verify(sectionService).findByIdAndUserId(SECTION_ID, USER_ID)
        verifyNoMoreInteractions(currentSectionRepository, sectionService)
    }

    @Test
    fun `setCurrentSection throws when section service cannot find section for user`() {
        `when`(currentSectionRepository.findById(USER_ID)).thenReturn(Optional.of(createCurrentSection()))
        `when`(sectionService.findByIdAndUserId(SECTION_ID, USER_ID)).thenReturn(null)

        assertThatThrownBy { service.setCurrentSection(USER_ID, SECTION_ID) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("Section $SECTION_ID not found for user $USER_ID")
        verify(currentSectionRepository).findById(USER_ID)
        verify(sectionService).findByIdAndUserId(SECTION_ID, USER_ID)
        verifyNoMoreInteractions(currentSectionRepository, sectionService)
    }

    @Test
    fun `resetCurrentSection clears selection and saves current section`() {
        val currentSection = createCurrentSection(createSection())
        `when`(currentSectionRepository.findById(USER_ID)).thenReturn(Optional.of(currentSection))

        service.resetCurrentSection(USER_ID)

        assertThat(currentSection.section).isNull()
        verify(currentSectionRepository).findById(USER_ID)
        verify(currentSectionRepository).save(currentSection)
        verifyNoMoreInteractions(currentSectionRepository, sectionService)
    }

    @Test
    fun `resetCurrentSection throws when current section record is missing`() {
        `when`(currentSectionRepository.findById(USER_ID)).thenReturn(Optional.empty())

        assertThatThrownBy { service.resetCurrentSection(USER_ID) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessage("Current section for user $USER_ID not found")
        verify(currentSectionRepository).findById(USER_ID)
        verifyNoMoreInteractions(currentSectionRepository, sectionService)
    }

    private fun createCurrentSection(section: Section? = null): CurrentSection =
        CurrentSection(userId = USER_ID, user = createUser(USER_ID), section = section)

    private fun createSection(): Section =
        Section(id = SECTION_ID, title = SECTION_TITLE, user = createUser(USER_ID))

    private fun createUser(id: Long): User = User(id = id, username = "user$id", languageCode = "en")

    private companion object {
        const val USER_ID = 42L
        const val SECTION_TITLE = "Inbox"
        val SECTION_ID: UUID = UUID.fromString("a9b08a4d-ea43-4482-bc95-4634b26519ae")
    }
}
