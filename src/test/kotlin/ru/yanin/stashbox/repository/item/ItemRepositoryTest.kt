package ru.yanin.stashbox.repository.item

import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Tag
import org.springframework.beans.factory.annotation.Autowired
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.domain.item.ItemAttachment
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.repository.AbstractDbIntegrationTest
import ru.yanin.stashbox.repository.section.SectionRepository
import ru.yanin.stashbox.repository.user.UserRepository
import java.util.UUID
import kotlin.test.Test

@Tag("integration")
class ItemRepositoryTest(
    @Autowired private val repository: ItemRepository,
    @Autowired private val sectionRepository: SectionRepository,
    @Autowired private val userRepository: UserRepository,
    @Autowired private val entityManager: EntityManager,
) : AbstractDbIntegrationTest() {
    @Test
    fun `findAllBySectionIdAndContentType returns only matching items`() {
        val section = createSection()
        val otherSection = sectionRepository.saveAndFlush(Section(title = "other", user = section.user))
        val first = Item(section = section, contentType = ContentType.TEXT, bodyText = "First")
        val second = Item(section = section, contentType = ContentType.TEXT, bodyText = "Second")
        repository.saveAllAndFlush(
            listOf(
                first,
                second,
                Item(section = section, contentType = ContentType.LINK),
                Item(section = otherSection, contentType = ContentType.TEXT),
            ),
        )
        entityManager.clear()

        val items = repository.findAllBySectionIdAndContentType(section.id, ContentType.TEXT)

        assertThat(items.map { it.id }).containsExactlyInAnyOrder(first.id, second.id)
        assertThat(items.map { it.bodyText }).containsExactlyInAnyOrder("First", "Second")
    }

    @Test
    fun `findAllBySectionIdAndContentType returns empty list without matches`() {
        val section = createSection()
        repository.saveAndFlush(Item(section = section, contentType = ContentType.TEXT))
        entityManager.clear()

        assertThat(repository.findAllBySectionIdAndContentType(section.id, ContentType.LINK)).isEmpty()
        assertThat(repository.findAllBySectionIdAndContentType(UUID.randomUUID(), ContentType.TEXT)).isEmpty()
    }

    @Test
    fun `findAllContentTypeSectionId should return distinct types for the given section`() {
        val section = createSection()
        val otherSection = sectionRepository.saveAndFlush(Section(title = "other", user = section.user))
        repository.saveAllAndFlush(
            listOf(
                Item(section = section, contentType = ContentType.TEXT),
                Item(section = section, contentType = ContentType.TEXT),
                Item(section = section, contentType = ContentType.LINK),
                Item(section = otherSection, contentType = ContentType.MEDIA),
            ),
        )
        entityManager.clear()

        val types = repository.findAllContentTypeSectionId(section.id)

        assertThat(types).containsExactlyInAnyOrder(ContentType.TEXT, ContentType.LINK)
    }

    @Test
    fun `findAllContentTypeSectionId should return empty list for an empty or missing section`() {
        val section = createSection()
        val otherSection = sectionRepository.saveAndFlush(Section(title = "other", user = section.user))
        repository.saveAndFlush(Item(section = otherSection, contentType = ContentType.TEXT))
        entityManager.clear()

        assertThat(repository.findAllContentTypeSectionId(section.id)).isEmpty()
        assertThat(repository.findAllContentTypeSectionId(UUID.randomUUID())).isEmpty()
    }

    @Test
    fun `save should persist item attachments`() {
        val section = createSection()
        val item = Item(section = section, title = "photo", contentType = ContentType.MEDIA)
        item.addAttachment(ItemAttachment(position = 1, mediaType = MediaType.PHOTO, telegramFileId = "file-1"))
        repository.saveAndFlush(item)
        entityManager.clear()

        val saved = repository.findById(item.id).orElseThrow()

        assertThat(saved.title).isEqualTo("photo")
        assertThat(saved.attachments).hasSize(1)
        assertThat(saved.attachments.single().telegramFileId).isEqualTo("file-1")
        assertThat(saved.attachments.single().mediaType).isEqualTo(MediaType.PHOTO)
    }

    private fun createSection(): Section {
        val user = userRepository.saveAndFlush(User(id = 42L, username = "user42", languageCode = "en"))
        return sectionRepository.saveAndFlush(Section(title = "main", user = user))
    }
}
