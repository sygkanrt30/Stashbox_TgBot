package ru.yanin.stashbox.service.item

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.domain.item.ItemAttachment
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.domain.item.TelegramItemMessage
import ru.yanin.stashbox.domain.item.TelegramItemMessageId
import ru.yanin.stashbox.dto.TextItemDto
import ru.yanin.stashbox.repository.item.ItemRepository
import ru.yanin.stashbox.service.section.CurrentSectionService
import java.util.UUID

@Tag("unit")
class ItemServiceImplTest {
    private lateinit var itemRepository: ItemRepository
    private lateinit var currentSectionService: CurrentSectionService
    private lateinit var service: ItemServiceImpl
    private lateinit var itemMessageService: TelegramItemMessageService

    @BeforeEach
    fun setUp() {
        itemRepository = mock(ItemRepository::class.java)
        currentSectionService = mock(CurrentSectionService::class.java)
        itemMessageService = mock(TelegramItemMessageService::class.java)
        service = ItemServiceImpl(itemRepository, currentSectionService, itemMessageService)
    }

    @Test
    fun `maps items from current section to text DTOs`() {
        val section = createSection()
        val first = Item(section = section, contentType = ContentType.TEXT, bodyText = "First")
        val second = Item(section = section, contentType = ContentType.TEXT, bodyText = "Second")
        `when`(currentSectionService.getCurrentSection(USER_ID)).thenReturn(section)
        `when`(itemRepository.findAllBySectionIdAndContentType(section.id, ContentType.TEXT))
            .thenReturn(listOf(first, second))

        val result = service.findAllByContentType(ContentType.TEXT, USER_ID)

        assertThat(result).containsExactly(
            TextItemDto(first.id, section.id, "First"),
            TextItemDto(second.id, section.id, "Second"),
        )
        verify(currentSectionService).getCurrentSection(USER_ID)
        verify(itemRepository).findAllBySectionIdAndContentType(section.id, ContentType.TEXT)
        verifyNoMoreInteractions(currentSectionService, itemRepository)
    }

    @Test
    fun `maps article photo file id`() {
        val section = createSection()
        val article = Item(section = section, contentType = ContentType.ARTICLE, bodyText = "Article")
        article.addAttachment(ItemAttachment(position = 1, mediaType = MediaType.PHOTO, telegramFileId = "photo-id"))
        `when`(currentSectionService.getCurrentSection(USER_ID)).thenReturn(section)
        `when`(itemRepository.findAllBySectionIdAndContentType(section.id, ContentType.ARTICLE))
            .thenReturn(listOf(article))

        assertThat(service.findAllByContentType(ContentType.ARTICLE, USER_ID)).containsExactly(
            TextItemDto(article.id, section.id, "Article", "photo-id"),
        )
    }

    @Test
    fun `propagates failure to find current section without querying items`() {
        val failure = IllegalStateException("No current section")
        `when`(currentSectionService.getCurrentSection(USER_ID)).thenThrow(failure)

        assertThatThrownBy { service.findAllByContentType(ContentType.TEXT, USER_ID) }
            .isSameAs(failure)

        verify(currentSectionService).getCurrentSection(USER_ID)
        verifyNoInteractions(itemRepository)
    }

    @Test
    fun `deletes item linked to Telegram message`() {
        val itemId = UUID.randomUUID()
        val mapping = TelegramItemMessage(TelegramItemMessageId(CHAT_ID, MESSAGE_ID), itemId)
        `when`(itemMessageService.find(CHAT_ID, MESSAGE_ID)).thenReturn(mapping)
        `when`(itemRepository.deleteItemById(itemId)).thenReturn(1)

        assertThat(service.deleteItem(CHAT_ID, MESSAGE_ID)).isTrue()

        verify(itemMessageService).find(CHAT_ID, MESSAGE_ID)
        verify(itemRepository).deleteItemById(itemId)
        verifyNoMoreInteractions(itemMessageService, itemRepository)
        verifyNoInteractions(currentSectionService)
    }

    @Test
    fun `returns false when linked item was not deleted`() {
        val itemId = UUID.randomUUID()
        val mapping = TelegramItemMessage(TelegramItemMessageId(CHAT_ID, MESSAGE_ID), itemId)
        `when`(itemMessageService.find(CHAT_ID, MESSAGE_ID)).thenReturn(mapping)
        `when`(itemRepository.deleteItemById(itemId)).thenReturn(0)

        assertThat(service.deleteItem(CHAT_ID, MESSAGE_ID)).isFalse()

        verify(itemMessageService).find(CHAT_ID, MESSAGE_ID)
        verify(itemRepository).deleteItemById(itemId)
        verifyNoMoreInteractions(itemMessageService, itemRepository)
    }

    @Test
    fun `throws when Telegram message has no linked item`() {
        `when`(itemMessageService.find(CHAT_ID, MESSAGE_ID)).thenReturn(null)

        assertThatThrownBy { service.deleteItem(CHAT_ID, MESSAGE_ID) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessage("Relation with any itemId by chatId=$CHAT_ID, messageId=$MESSAGE_ID not found")

        verify(itemMessageService).find(CHAT_ID, MESSAGE_ID)
        verifyNoMoreInteractions(itemMessageService)
        verifyNoInteractions(itemRepository)
    }

    private fun createSection(): Section = Section(
        id = SECTION_ID,
        title = "Inbox",
        user = User(id = USER_ID, username = "user$USER_ID", languageCode = "en"),
    )

    private companion object {
        const val USER_ID = 42L
        const val CHAT_ID = 123L
        const val MESSAGE_ID = 10
        val SECTION_ID: UUID = UUID.fromString("a9b08a4d-ea43-4482-bc95-4634b26519ae")
    }
}
