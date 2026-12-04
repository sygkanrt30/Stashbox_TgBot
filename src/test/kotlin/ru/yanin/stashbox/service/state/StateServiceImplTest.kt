package ru.yanin.stashbox.service.state

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import ru.yanin.stashbox.domain.ActionState
import ru.yanin.stashbox.repository.state.StateRepository
import java.util.Optional

@Tag("unit")
class StateServiceImplTest {
    private lateinit var stateRepository: StateRepository
    private lateinit var stateService: StateServiceImpl

    @BeforeEach
    fun setUp() {
        stateRepository = mock(StateRepository::class.java)
        stateService = StateServiceImpl(stateRepository)
    }

    @Test
    fun `loadCurrentState returns state when found`() {
        val state = ActionState(userId = 42L, currentAction = State.CREATE_SECTION)
        `when`(stateRepository.findById(42L)).thenReturn(Optional.of(state))

        val result = stateService.loadCurrentState(42L)

        assertThat(result).isEqualTo(state)
        verify(stateRepository).findById(42L)
        verifyNoMoreInteractions(stateRepository)
    }

    @Test
    fun `loadCurrentState throws exception when state not found`() {
        `when`(stateRepository.findById(42L)).thenReturn(Optional.empty())

        assertThatThrownBy { stateService.loadCurrentState(42L) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessage("State with user id 42 not found")
        verify(stateRepository).findById(42L)
        verifyNoMoreInteractions(stateRepository)
    }

    @Test
    fun `updateState updates current state`() {
        stateService.updateState(42L, State.CREATE_SECTION)

        verify(stateRepository).updateCurrentState(42L, State.CREATE_SECTION)
        verifyNoMoreInteractions(stateRepository)
    }

    @Test
    fun `reset resets state to idle`() {
        stateService.reset(42L)

        verify(stateRepository).updateCurrentState(42L, State.IDLE)
        verifyNoMoreInteractions(stateRepository)
    }
}
