package ru.yanin.stashbox.service.state

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.yanin.stashbox.domain.ActionState
import ru.yanin.stashbox.repository.state.StateRepository

@Service
class StateServiceImpl(
    private val stateRepository: StateRepository,
) : StateService {
    companion object {
        private val log = LoggerFactory.getLogger(StateServiceImpl::class.java)
    }

    override fun loadCurrentState(userId: Long): ActionState = stateRepository.findById(userId).orElseThrow {
        IllegalStateException("State with user id $userId not found")
    }

    @Transactional
    override fun updateState(userId: Long, state: State) {
        stateRepository.updateCurrentState(userId, state)
        log.debug("State with user id {} updated; state = {}", userId, state)
    }
}
