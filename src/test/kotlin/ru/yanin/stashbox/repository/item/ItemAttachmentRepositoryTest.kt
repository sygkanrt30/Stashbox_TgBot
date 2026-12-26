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
        itemRepository.saveAllAndFlush(listOf(item, otherItem))
        entityManager.clear()

        assertThat(repository.findAllMediaTypeSectionId(section.id.toString()))
            .containsExactlyInAnyOrder(MediaType.PHOTO, MediaType.VIDEO)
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

        assertThat(repository.findAllMediaTypeSectionId(section.id.toString())).isEmpty()
        assertThat(repository.findAllMediaTypeSectionId(UUID.randomUUID().toString())).isEmpty()
    }
}
