package ru.yanin.stashbox.repository.state

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import ru.yanin.stashbox.domain.ActionState
import ru.yanin.stashbox.service.state.State

@Repository
interface StateRepository : JpaRepository<ActionState, Long> {

    @Modifying
    @Query("UPDATE ActionState a SET a.currentAction = :state WHERE a.userId = :userId")
    fun updateCurrentState(userId: Long, state: State)
}
