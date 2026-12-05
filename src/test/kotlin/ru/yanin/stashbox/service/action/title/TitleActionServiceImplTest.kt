package ru.yanin.stashbox.service.action.title

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.domain.ActionState
import ru.yanin.stashbox.service.action.title.strategy.TitleActionStrategy
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Tag("unit")
class TitleActionServiceImplTest {
    private lateinit var stateService: StateService
    private lateinit var firstStrategy: TitleActionStrategy
    private lateinit var secondStrategy: TitleActionStrategy
    private lateinit var titleActionService: TitleActionServiceImpl

    @BeforeEach
    fun setUp() {
        stateService = mock(StateService::class.java)
        firstStrategy = mock(TitleActionStrategy::class.java)
        secondStrategy = mock(TitleActionStrategy::class.java)
        titleActionService = TitleActionServiceImpl(stateService, listOf(firstStrategy, secondStrategy))
    }

    @Test
    fun `handleTitle delegates to strategy supporting current state`() {
        stubCurrentState(State.CREATE_SECTION)
        `when`(firstStrategy.supports(State.CREATE_SECTION)).thenReturn(false)
        `when`(secondStrategy.supports(State.CREATE_SECTION)).thenReturn(true)
        `when`(secondStrategy.handle(TITLE, USER_ID)).thenReturn(MessageText.SECTION_CREATED)

        val result = titleActionService.handleTitle(TITLE, USER_ID)

        assertThat(result.answerMessage).isEqualTo(MessageText.SECTION_CREATED)
        assertThat(result.isActionWithSection).isTrue()
        verify(stateService).loadCurrentState(USER_ID)
        verify(firstStrategy).supports(State.CREATE_SECTION)
        verify(secondStrategy).supports(State.CREATE_SECTION)
        verify(secondStrategy).handle(TITLE, USER_ID)
        verify(firstStrategy, never()).handle(TITLE, USER_ID)
        verifyNoMoreInteractions(stateService, firstStrategy, secondStrategy)
    }

    @Test
    fun `handleTitle returns SORRY when no strategy supports current state`() {
        stubCurrentState(State.IDLE)
        `when`(firstStrategy.supports(State.IDLE)).thenReturn(false)
        `when`(secondStrategy.supports(State.IDLE)).thenReturn(false)

        val result = titleActionService.handleTitle(TITLE, USER_ID)

        assertThat(result.answerMessage).isEqualTo(MessageText.SORRY)
        assertThat(result.isActionWithSection).isFalse()
        verify(stateService).loadCurrentState(USER_ID)
        verify(firstStrategy).supports(State.IDLE)
        verify(secondStrategy).supports(State.IDLE)
        verify(firstStrategy, never()).handle(TITLE, USER_ID)
        verify(secondStrategy, never()).handle(TITLE, USER_ID)
        verifyNoMoreInteractions(stateService, firstStrategy, secondStrategy)
    }

    @Test
    fun `handleTitle keeps section management flag from state when no strategy found`() {
        stubCurrentState(State.CREATE_SECTION)
        `when`(firstStrategy.supports(State.CREATE_SECTION)).thenReturn(false)
        `when`(secondStrategy.supports(State.CREATE_SECTION)).thenReturn(false)

        val result = titleActionService.handleTitle(TITLE, USER_ID)

        assertThat(result.answerMessage).isEqualTo(MessageText.SORRY)
        assertThat(result.isActionWithSection).isTrue()
        verify(stateService).loadCurrentState(USER_ID)
        verify(firstStrategy).supports(State.CREATE_SECTION)
        verify(secondStrategy).supports(State.CREATE_SECTION)
        verifyNoMoreInteractions(stateService, firstStrategy, secondStrategy)
    }

    private fun stubCurrentState(state: State) {
        `when`(stateService.loadCurrentState(USER_ID))
            .thenReturn(ActionState(userId = USER_ID, currentAction = state))
    }

    private companion object {
        private const val USER_ID = 42L
        private const val TITLE = "first"
    }
}
