package ru.yanin.stashbox.repository.section

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Tag
import org.springframework.beans.factory.annotation.Autowired
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.repository.AbstractDbIntegrationTest
import ru.yanin.stashbox.repository.state.StateRepository
import ru.yanin.stashbox.repository.user.UserRepository
import kotlin.test.Test

@Tag("integration")
class SectionRepositoryTest(
    @Autowired private val repository: SectionRepository,
    @Autowired private val userRepository: UserRepository,
    @Autowired private val stateRepository: StateRepository,
) : AbstractDbIntegrationTest() {
    @AfterEach
    fun clean() {
        repository.deleteAll()
        stateRepository.deleteAll()
        userRepository.deleteAll()
    }

    @Test
    fun `findAllByUserId should return only sections of the given user`() {
        val firstUser = createUser(42L)
        val secondUser = createUser(43L)
        createSection(firstUser, "first")
        createSection(firstUser, "second")
        createSection(secondUser, "third")

        val sections = repository.findAllByUserId(firstUser.id)

        assertThat(sections.map { it.title }).containsExactlyInAnyOrder("first", "second")
    }

    @Test
    fun `findAllByUserId should return empty set when user has no sections`() {
        val user = createUser(42L)

        val sections = repository.findAllByUserId(user.id)

        assertThat(sections).isEmpty()
    }

    @Test
    fun `deleteSectionByTitleAndUserId should delete section and return 1`() {
        val user = createUser(42L)
        createSection(user, "first")
        createSection(user, "second")

        val affectedRows = repository.deleteSectionByTitleAndUserId("first", user.id)

        assertThat(affectedRows).isEqualTo(1)
        assertThat(repository.findAllByUserId(user.id).map { it.title }).containsExactly("second")
    }

    @Test
    fun `deleteSectionByTitleAndUserId should return 0 when section does not exist`() {
        val user = createUser(42L)
        createSection(user, "first")

        val affectedRows = repository.deleteSectionByTitleAndUserId("unknown", user.id)

        assertThat(affectedRows).isEqualTo(0)
        assertThat(repository.findAllByUserId(user.id).map { it.title }).containsExactly("first")
    }

    @Test
    fun `deleteSectionByTitleAndUserId should not delete section of another user`() {
        val firstUser = createUser(42L)
        val secondUser = createUser(43L)
        createSection(firstUser, "first")
        createSection(secondUser, "first")

        val affectedRows = repository.deleteSectionByTitleAndUserId("first", firstUser.id)

        assertThat(affectedRows).isEqualTo(1)
        assertThat(repository.findAllByUserId(firstUser.id)).isEmpty()
        assertThat(repository.findAllByUserId(secondUser.id).map { it.title }).containsExactly("first")
    }

    private fun createUser(id: Long): User =
        userRepository.saveAndFlush(User(id = id, username = "user$id", languageCode = "en"))

    private fun createSection(user: User, title: String): Section =
        repository.saveAndFlush(Section(user = user, title = title))
}
