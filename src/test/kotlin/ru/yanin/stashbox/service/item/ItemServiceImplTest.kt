package ru.yanin.stashbox.service.item

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.doThrow
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.chat.Chat
import org.telegram.telegrambots.meta.api.objects.message.Message
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.repository.item.ItemRepository
import ru.yanin.stashbox.service.item.buffer.PendingItemTitleBuffer
import org.telegram.telegrambots.meta.api.objects.User as TelegramUser

@Tag("unit")
class ItemServiceImplTest {
    private lateinit var buffer: PendingItemTitleBuffer
    private lateinit var itemFactory: ItemFactory
    private lateinit var itemRepository: ItemRepository
    private lateinit var service: ItemServiceImpl

    @BeforeEach
    fun setUp() {
        buffer = mock(PendingItemTitleBuffer::class.java)
        itemFactory = mock(ItemFactory::class.java)
        itemRepository = mock(ItemRepository::class.java)
        service = ItemServiceImpl(buffer, itemFactory, itemRepository)
    }

    @Test
    fun `creates item and adds it to buffer`() {
        val update = createUpdate("Some item text")
        val item = createItem()
        `when`(itemFactory.createFrom(USER_ID, update)).thenReturn(item)
        `when`(buffer.add(USER_ID, item)).thenReturn(true)

        val result = service.addItemInBuffer(USER_ID, update)

        assertThat(result).isTrue()
        verify(itemFactory).createFrom(USER_ID, update)
        verify(buffer).add(USER_ID, item)
        verifyNoMoreInteractions(itemFactory, buffer)
    }

    @Test
    fun `propagates duplicate item exception from buffer`() {
        val update = createUpdate("Some item text")
        val item = createItem()
        val exception = IllegalStateException("Item for userId=$USER_ID is already in the buffer")
        `when`(itemFactory.createFrom(USER_ID, update)).thenReturn(item)
        doThrow(exception).`when`(buffer).add(USER_ID, item)

        assertThatThrownBy { service.addItemInBuffer(USER_ID, update) }
            .isSameAs(exception)

        verify(itemFactory).createFrom(USER_ID, update)
        verify(buffer).add(USER_ID, item)
        verifyNoMoreInteractions(itemFactory, buffer)
    }

    private fun createItem(): Item = Item(
        section = Section(
            title = "Test section",
            user = User(id = USER_ID, username = "test-user", languageCode = "ru"),
        ),
        contentType = ContentType.TEXT,
        bodyText = "Some item text",
    )

    private fun createUpdate(text: String): Update {
        val sender = TelegramUser.builder().id(USER_ID).firstName("Test").isBot(false).build()
        val chat = Chat.builder().id(CHAT_ID).type("private").build()
        val message = Message.builder().messageId(1).from(sender).chat(chat).text(text).build()
        return Update().apply { setMessage(message) }
    }

    private companion object {
        const val USER_ID = 123L
        const val CHAT_ID = 456L
    }
}
