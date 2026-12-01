package ru.yanin.stashbox.service.state

import org.springframework.transaction.annotation.Transactional
import ru.yanin.stashbox.domain.ActionState

interface StateService {
    fun loadCurrentState(userId: Long): ActionState

    fun updateState(userId: Long, state: State)

    @Transactional
    fun reset(userId: Long) {
        updateState(userId, State.IDLE)
    }
}
