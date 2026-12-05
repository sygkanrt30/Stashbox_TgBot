package ru.yanin.stashbox.service.action.title.strategy.section.managment

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.doThrow
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.service.section.SectionService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Tag("unit")
class AddSectionStrategyTest {
    private lateinit var sectionService: SectionService
    private lateinit var stateService: StateService
    private lateinit var addSectionStrategy: AddSectionStrategy

    @BeforeEach
    fun setUp() {
        sectionService = mock(SectionService::class.java)
        stateService = mock(StateService::class.java)
        addSectionStrategy = AddSectionStrategy(sectionService, stateService)
    }

    @Test
    fun `supports returns true only for CREATE_SECTION state`() {
        assertThat(addSectionStrategy.supports(State.CREATE_SECTION)).isTrue()
        assertThat(addSectionStrategy.supports(State.IDLE)).isFalse()
    }

    @Test
    fun `handle creates section resets state and returns SECTION_CREATED`() {
        val result = addSectionStrategy.handle(TITLE, USER_ID)

        assertThat(result).isEqualTo(MessageText.SECTION_CREATED)
        verify(sectionService).createSection(USER_ID, TITLE)
        verify(stateService).reset(USER_ID)
        verifyNoMoreInteractions(sectionService, stateService)
    }

    @Test
    fun `handle returns SORRY and resets state when section creation fails`() {
        doThrow(RuntimeException("section creation failed"))
            .`when`(sectionService)
            .createSection(USER_ID, TITLE)

        val result = addSectionStrategy.handle(TITLE, USER_ID)

        assertThat(result).isEqualTo(MessageText.SORRY)
        verify(sectionService).createSection(USER_ID, TITLE)
        verify(stateService).reset(USER_ID)
        verifyNoMoreInteractions(sectionService, stateService)
    }

    private companion object {
        private const val USER_ID = 42L
        private const val TITLE = "first"
    }
}
