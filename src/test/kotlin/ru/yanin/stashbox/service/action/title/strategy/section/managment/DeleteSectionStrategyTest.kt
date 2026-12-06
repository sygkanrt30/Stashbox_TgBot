package ru.yanin.stashbox.service.action.title.strategy.section.managment

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.doThrow
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.service.section.SectionService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Tag("unit")
class DeleteSectionStrategyTest {
    private lateinit var sectionService: SectionService
    private lateinit var stateService: StateService
    private lateinit var deleteSectionStrategy: DeleteSectionStrategy

    @BeforeEach
    fun setUp() {
        sectionService = mock(SectionService::class.java)
        stateService = mock(StateService::class.java)
        deleteSectionStrategy = DeleteSectionStrategy(sectionService, stateService)
    }

    @Test
    fun `supports returns true only for DELETE_SECTION state`() {
        assertThat(deleteSectionStrategy.supports(State.DELETE_SECTION)).isTrue()
        assertThat(deleteSectionStrategy.supports(State.IDLE)).isFalse()
        assertThat(deleteSectionStrategy.supports(State.CREATE_SECTION)).isFalse()
    }

    @Test
    fun `handle returns SECTION_DELETED and resets state when section is deleted`() {
        doReturn(true)
            .`when`(sectionService)
            .deleteSection(USER_ID, TITLE)

        val result = deleteSectionStrategy.handle(TITLE, USER_ID)

        assertThat(result).isEqualTo(MessageText.SECTION_DELETED)
        verify(sectionService).deleteSection(USER_ID, TITLE)
        verify(stateService).reset(USER_ID)
        verifyNoMoreInteractions(sectionService, stateService)
    }

    @Test
    fun `handle returns NO_SECTION_WITH_THIS_NAME and resets state when section is not found`() {
        doReturn(false)
            .`when`(sectionService)
            .deleteSection(USER_ID, TITLE)

        val result = deleteSectionStrategy.handle(TITLE, USER_ID)

        assertThat(result).isEqualTo(MessageText.NO_SECTION_WITH_THIS_NAME)
        verify(sectionService).deleteSection(USER_ID, TITLE)
        verify(stateService).reset(USER_ID)
        verifyNoMoreInteractions(sectionService, stateService)
    }

    @Test
    fun `handle returns SORRY and resets state when section deletion fails`() {
        doThrow(RuntimeException("section deletion failed"))
            .`when`(sectionService)
            .deleteSection(USER_ID, TITLE)

        val result = deleteSectionStrategy.handle(TITLE, USER_ID)

        assertThat(result).isEqualTo(MessageText.SORRY)
        verify(sectionService).deleteSection(USER_ID, TITLE)
        verify(stateService).reset(USER_ID)
        verifyNoMoreInteractions(sectionService, stateService)
    }

    private companion object {
        private const val USER_ID = 42L
        private const val TITLE = "first"
    }
}
