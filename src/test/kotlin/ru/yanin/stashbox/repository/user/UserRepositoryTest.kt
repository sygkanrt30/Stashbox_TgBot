package ru.yanin.stashbox.repository.user

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Tag
import org.springframework.beans.factory.annotation.Autowired
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.repository.AbstractDbIntegrationTest
import java.time.Duration
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertTrue

@Tag("integration")
class UserRepositoryTest(
    @Autowired private val repository: UserRepository,
) : AbstractDbIntegrationTest() {
    @AfterEach
    fun clean() {
        repository.deleteAll()
    }

    @Test
    fun `should return 1 if user doesn't exist`() {
        val id = 12L

        val affectedRows = repository.insertIfNotExists(id, "john", "en")
        val now = Instant.now()

        val user = repository.findById(id).get()
        assertThat(user.id).isEqualTo(id)
        assertThat(affectedRows).isEqualTo(1)
        assertTrue { Duration.between(user.startUseBotAt, now).abs() < Duration.ofSeconds(1) }
    }

    @Test
    fun `should return 0 if user exists`() {
        val id = 12L
        val languageCode = "en"
        val user = User(id, "john", languageCode)
        repository.saveAndFlush(user)

        val affectedRows = repository.insertIfNotExists(id, "john", "ru")

        val userFromDb = repository.findById(id).get()
        assertThat(affectedRows).isEqualTo(0)
        assertThat(userFromDb.languageCode).isEqualTo(languageCode)
    }
}
