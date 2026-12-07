package ru.yanin.stashbox.service.action.title.strategy.section.managment

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.service.section.SectionService
import ru.yanin.stashbox.service.state.StateService

@Tag("unit")
class DeleteAllSectionStrategyTest {
    private lateinit var sectionService: SectionService
    private lateinit var stateService: StateService
    private lateinit var deleteAllSectionStrategy: DeleteAllSectionStrategy

    @BeforeEach
    fun setUp() {
        sectionService = mock(SectionService::class.java)
        stateService = mock(StateService::class.java)
        deleteAllSectionStrategy = DeleteAllSectionStrategy(sectionService, stateService, YES)
    }

    @Test
    fun `handle returns ALL_SECTIONS_DELETED and resets state when text == yes and all sections are deleted`() {
        val result = deleteAllSectionStrategy.handle(YES, USER_ID)

        assertThat(result).isEqualTo(MessageText.ALL_SECTIONS_DELETED)
        verify(sectionService).deleteAllSections(USER_ID)
        verify(stateService).reset(USER_ID)
        verifyNoMoreInteractions(sectionService, stateService)
    }

    @Test
    fun `handle returns ALL_SECTIONS_DELETED and resets state when text == YES and all sections are deleted`() {
        val result = deleteAllSectionStrategy.handle(YES.uppercase(), USER_ID)

        assertThat(result).isEqualTo(MessageText.ALL_SECTIONS_DELETED)
        verify(sectionService).deleteAllSections(USER_ID)
        verify(stateService).reset(USER_ID)
        verifyNoMoreInteractions(sectionService, stateService)
    }

    @Test
    fun `handle returns CANCEL and resets state when text != yes`() {
        val result = deleteAllSectionStrategy.handle(CANCEL, USER_ID)

        assertThat(result).isEqualTo(MessageText.CANCEL)
        verify(sectionService, never()).deleteAllSections(USER_ID)
        verify(stateService).reset(USER_ID)
    }

    @Test
    fun `handle returns SORRY and resets state when sections deletion fails`() {
        doThrow(RuntimeException("section deletion failed"))
            .`when`(sectionService)
            .deleteAllSections(USER_ID)

        val result = deleteAllSectionStrategy.handle(YES, USER_ID)

        assertThat(result).isEqualTo(MessageText.SORRY)
        verify(sectionService).deleteAllSections(USER_ID)
        verify(stateService).reset(USER_ID)
    }

    private companion object {
        private const val USER_ID = 42L
        private const val YES = "yes"
        private const val CANCEL = "cancel"
    }
}
