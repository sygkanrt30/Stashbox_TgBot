package ru.yanin.stashbox.repository.item

import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.domain.item.TelegramItemMessageId
import ru.yanin.stashbox.repository.AbstractDbIntegrationTest
import ru.yanin.stashbox.repository.section.SectionRepository
import ru.yanin.stashbox.repository.user.UserRepository
import java.util.UUID

@Tag("integration")
class TelegramItemMessageRepositoryTest(
    @Autowired private val repository: TelegramItemMessageRepository,
    @Autowired private val itemRepository: ItemRepository,
    @Autowired private val sectionRepository: SectionRepository,
    @Autowired private val userRepository: UserRepository,
    @Autowired private val entityManager: EntityManager,
) : AbstractDbIntegrationTest() {
    @Test
    fun `stores multiple messages for one item and distinguishes chats`() {
        val item = createItem()
        assertThat(repository.insertIfAbsent(123L, 10, item.id.toString())).isEqualTo(1)
        assertThat(repository.insertIfAbsent(123L, 11, item.id.toString())).isEqualTo(1)
        assertThat(repository.insertIfAbsent(456L, 10, item.id.toString())).isEqualTo(1)
        entityManager.clear()

        assertThat(repository.findById(TelegramItemMessageId(123L, 10)).orElseThrow().itemId).isEqualTo(item.id)
        assertThat(repository.findById(TelegramItemMessageId(123L, 11)).orElseThrow().itemId).isEqualTo(item.id)
        assertThat(repository.findById(TelegramItemMessageId(456L, 10)).orElseThrow().itemId).isEqualTo(item.id)
    }

    @Test
    fun `duplicate message does not overwrite existing item`() {
        val first = createItem()
        val second = itemRepository.saveAndFlush(Item(section = first.section, contentType = ContentType.TEXT))
        repository.insertIfAbsent(123L, 10, first.id.toString())

        assertThat(repository.insertIfAbsent(123L, 10, first.id.toString())).isZero()
        assertThat(repository.insertIfAbsent(123L, 10, second.id.toString())).isZero()
        entityManager.clear()
        assertThat(repository.findById(TelegramItemMessageId(123L, 10)).orElseThrow().itemId).isEqualTo(first.id)
    }

    @Test
    fun `deletes only the requested mapping`() {
        val item = createItem()
        repository.insertIfAbsent(123L, 10, item.id.toString())
        repository.insertIfAbsent(456L, 10, item.id.toString())

        assertThat(repository.deleteMapping(123L, 10)).isEqualTo(1)
        assertThat(repository.deleteMapping(123L, 10)).isZero()
        entityManager.clear()
        assertThat(repository.findById(TelegramItemMessageId(123L, 10))).isEmpty()
        assertThat(repository.findById(TelegramItemMessageId(456L, 10))).isPresent()
        assertThat(itemRepository.findById(item.id)).isPresent()
    }

    @Test
    fun `deleting item cascades to its message mappings`() {
        val item = createItem()
        repository.insertIfAbsent(123L, 10, item.id.toString())
        itemRepository.delete(item)
        itemRepository.flush()
        entityManager.clear()

        assertThat(repository.findById(TelegramItemMessageId(123L, 10))).isEmpty()
    }

    private fun createItem(): Item {
        val user = userRepository.saveAndFlush(User(id = 42L, username = "user42", languageCode = "en"))
        val section = sectionRepository.saveAndFlush(Section(title = "main", user = user))
        return itemRepository.saveAndFlush(Item(id = UUID.randomUUID(), section = section, contentType = ContentType.TEXT))
    }
}
