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
import ru.yanin.stashbox.domain.item.ItemAttachment
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.repository.AbstractDbIntegrationTest
import ru.yanin.stashbox.repository.section.SectionRepository
import ru.yanin.stashbox.repository.user.UserRepository
import java.util.UUID

@Tag("integration")
class ItemAttachmentRepositoryTest(
    @Autowired private val repository: ItemAttachmentRepository,
    @Autowired private val itemRepository: ItemRepository,
    @Autowired private val sectionRepository: SectionRepository,
    @Autowired private val userRepository: UserRepository,
    @Autowired private val entityManager: EntityManager,
) : AbstractDbIntegrationTest() {
    @Test
    fun `findAllMediaTypeSectionId returns distinct media types for the given section`() {
        val user = userRepository.saveAndFlush(User(id = 42L, username = "user42", languageCode = "en"))
        val section = sectionRepository.saveAndFlush(Section(title = "main", user = user))
        val other = sectionRepository.saveAndFlush(Section(title = "other", user = user))
        val item = Item(section = section, contentType = ContentType.MEDIA)
        item.addAttachment(ItemAttachment(position = 1, mediaType = MediaType.PHOTO, telegramFileId = "photo-1"))
        item.addAttachment(ItemAttachment(position = 2, mediaType = MediaType.PHOTO, telegramFileId = "photo-2"))
        item.addAttachment(ItemAttachment(position = 3, mediaType = MediaType.VIDEO, telegramFileId = "video-1"))
        val otherItem = Item(section = other, contentType = ContentType.MEDIA)
        otherItem.addAttachment(ItemAttachment(position = 1, mediaType = MediaType.AUDIO, telegramFileId = "audio-1"))
        val article = Item(section = section, contentType = ContentType.ARTICLE)
        article.addAttachment(ItemAttachment(position = 1, mediaType = MediaType.PHOTO, telegramFileId = "article-photo"))
        article.addAttachment(ItemAttachment(position = 2, mediaType = MediaType.DOCUMENT, telegramFileId = "article-doc"))
        itemRepository.saveAllAndFlush(listOf(item, otherItem, article))
        entityManager.clear()

        assertThat(repository.findAllMediaTypeSectionId(section.id))
            .containsExactlyInAnyOrder(MediaType.PHOTO, MediaType.VIDEO)
        val matchingItems = itemRepository.findItemsWithMediaType(section.id, MediaType.PHOTO)
        assertThat(matchingItems.map { it.id }).containsExactly(item.id)
        assertThat(matchingItems.single().attachments.map { it.mediaType })
            .containsExactlyInAnyOrder(MediaType.PHOTO, MediaType.PHOTO, MediaType.VIDEO)
    }

    @Test
    fun `findAllMediaTypeSectionId returns empty list for empty or missing section`() {
        val user = userRepository.saveAndFlush(User(id = 42L, username = "user42", languageCode = "en"))
        val section = sectionRepository.saveAndFlush(Section(title = "main", user = user))
        val other = sectionRepository.saveAndFlush(Section(title = "other", user = user))
        val item = Item(section = other, contentType = ContentType.MEDIA)
        item.addAttachment(ItemAttachment(position = 1, mediaType = MediaType.PHOTO, telegramFileId = "photo-1"))
        itemRepository.saveAndFlush(item)
        entityManager.clear()

        assertThat(repository.findAllMediaTypeSectionId(section.id)).isEmpty()
        assertThat(repository.findAllMediaTypeSectionId(UUID.randomUUID())).isEmpty()
    }
}
