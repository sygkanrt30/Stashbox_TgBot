package ru.yanin.stashbox.service.section

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.*
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.excpetion.SectionNameMustBeUniqueForUserException
import ru.yanin.stashbox.repository.section.SectionRepository
import ru.yanin.stashbox.service.user.UserService
import java.util.Optional

@Tag("unit")
class SectionServiceImplTest {
    private lateinit var sectionRepository: SectionRepository
    private lateinit var userService: UserService
    private lateinit var sectionService: SectionServiceImpl

    @BeforeEach
    fun setUp() {
        sectionRepository = mock(SectionRepository::class.java)
        userService = mock(UserService::class.java)
        sectionService = SectionServiceImpl(sectionRepository, userService)
    }

    @Test
    fun `loadAllSectionsByUserId returns map of titles to ids`() {
        val user = User(id = 42L, username = "john", languageCode = "en")
        val first = Section(title = "first", user = user)
        val second = Section(title = "second", user = user)
        `when`(sectionRepository.findAllByUserId(42L)).thenReturn(mutableSetOf(first, second))

        val result = sectionService.loadAllSectionsByUserId(42L)

        assertThat(result).isEqualTo(mapOf("first" to first.id, "second" to second.id))
        verify(sectionRepository).findAllByUserId(42L)
        verifyNoMoreInteractions(sectionRepository)
    }

    @Test
    fun `loadAllSectionsByUserId returns empty map when user has no sections`() {
        `when`(sectionRepository.findAllByUserId(42L)).thenReturn(mutableSetOf())

        val result = sectionService.loadAllSectionsByUserId(42L)

        assertThat(result).isEmpty()
        verify(sectionRepository).findAllByUserId(42L)
        verifyNoMoreInteractions(sectionRepository)
    }

    @Test
    fun `findByIdAndUserId returns section when it belongs to user`() {
        val user = User(id = 42L, username = "john", languageCode = "en")
        val section = Section(title = "first", user = user)
        `when`(sectionRepository.findById(section.id)).thenReturn(Optional.of(section))

        val result = sectionService.findByIdAndUserId(section.id, user.id)

        assertThat(result).isEqualTo(section)
        verify(sectionRepository).findById(section.id)
        verifyNoMoreInteractions(sectionRepository)
    }

    @Test
    fun `findByIdAndUserId returns null when section belongs to another user`() {
        val owner = User(id = 42L, username = "john", languageCode = "en")
        val anotherUser = User(id = 43L, username = "jane", languageCode = "en")
        val section = Section(title = "first", user = owner)
        `when`(sectionRepository.findById(section.id)).thenReturn(Optional.of(section))

        val result = sectionService.findByIdAndUserId(section.id, anotherUser.id)

        assertThat(result).isNull()
        verify(sectionRepository).findById(section.id)
        verifyNoMoreInteractions(sectionRepository)
    }

    @Test
    fun `createSection saves section with given title and resolved user`() {
        val user = User(id = 42L, username = "john", languageCode = "en")
        val sectionCaptor: ArgumentCaptor<Section> = ArgumentCaptor.forClass(Section::class.java)
        `when`(userService.findById(42L)).thenReturn(user)

        sectionService.createSection(42L, "first")

        verify(userService).findById(42L)
        verify(sectionRepository).saveAndFlush(sectionCaptor.capture())
        verifyNoMoreInteractions(userService, sectionRepository)
        assertThat(sectionCaptor.value.title).isEqualTo("first")
        assertThat(sectionCaptor.value.user).isEqualTo(user)
    }

    @Test
    fun `createSection throws SectionNameMustBeUniqueForUserException`() {
        val user = User(id = 42L, username = "john", languageCode = "en")
        val exception = SectionNameMustBeUniqueForUserException("Section with name first already exists", null)
        `when`(userService.findById(42L)).thenReturn(user)
        `when`(sectionRepository.saveAndFlush(any(Section::class.java))).thenThrow(exception)

        assertThatThrownBy { sectionService.createSection(42L, "first") }
            .isSameAs(exception)

        verify(userService).findById(42L)
        verify(sectionRepository).saveAndFlush(any(Section::class.java))
        verifyNoMoreInteractions(userService, sectionRepository)
    }
}
