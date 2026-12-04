package ru.yanin.stashbox.repository.state

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Tag
import org.springframework.beans.factory.annotation.Autowired
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.repository.AbstractDbIntegrationTest
import ru.yanin.stashbox.repository.user.UserRepository
import ru.yanin.stashbox.service.state.State
import kotlin.test.Test

@Tag("integration")
class StateRepositoryTest(
    @Autowired private val repository: StateRepository,
    @Autowired private val userRepository: UserRepository,
) : AbstractDbIntegrationTest() {
    @AfterEach
    fun clean() {
        repository.deleteAll()
        userRepository.deleteAll()
    }

    @Test
    fun `should create state with idle action after user insert`() {
        val userId = createUser()

        val state = repository.findById(userId).orElseThrow()

        assertThat(state.userId).isEqualTo(userId)
        assertThat(state.currentAction).isEqualTo(State.IDLE)
        assertThat(state.updatedAt).isNull()
    }

    @Test
    fun `should update current state`() {
        val userId = createUser()

        repository.updateCurrentState(userId, State.CREATE_SECTION)

        val state = repository.findById(userId).orElseThrow()
        assertThat(state.currentAction).isEqualTo(State.CREATE_SECTION)
    }

    @Test
    fun `should update state only for the given user`() {
        val firstUserId = createUser(42L)
        val secondUserId = createUser(43L)

        repository.updateCurrentState(firstUserId, State.CREATE_SECTION)

        assertThat(repository.findById(firstUserId).orElseThrow().currentAction)
            .isEqualTo(State.CREATE_SECTION)
        assertThat(repository.findById(secondUserId).orElseThrow().currentAction)
            .isEqualTo(State.IDLE)
    }

    @Test
    fun `should set updateAt when state is updated`() {
        val userId = createUser()

        repository.updateCurrentState(userId, State.CREATE_SECTION)

        val state = repository.findById(userId).orElseThrow()
        assertThat(state.updatedAt).isNotNull()
    }

    private fun createUser(id: Long = 42L): Long {
        userRepository.saveAndFlush(User(id = id, username = "user$id", languageCode = "en"))
        return id
    }
}
