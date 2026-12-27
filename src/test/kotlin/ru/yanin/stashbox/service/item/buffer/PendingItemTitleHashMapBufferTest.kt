package ru.yanin.stashbox.service.item.buffer

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.domain.item.ItemAttachment
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.service.item.DefaultTitleResolver
import ru.yanin.stashbox.service.item.util.LinksPayloadMapper
import ru.yanin.stashbox.service.item.util.MessageContentTypeResolver
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

@Tag("unit")
class PendingItemTitleHashMapBufferTest {
    private lateinit var buffer: PendingItemTitleHashMapBuffer

    @BeforeEach
    fun setUp() {
        val mapper = LinksPayloadMapper()
        buffer = PendingItemTitleHashMapBuffer(DefaultTitleResolver(mapper), MessageContentTypeResolver(200, 120), mapper)
    }

    @Test
    fun `should remove item from buffer and return copy of item`() {
        val userId = 1L
        val bodyText = "Some text....."
        val item = createItem(bodyText, userId)
        buffer.add(userId, item)

        buffer.setTitle(userId, "Some text.....")
        val itemFromBuffer = buffer.takeIfTitleSet(userId)!!

        assertThat(itemFromBuffer).isEqualTo(item)
        assertThat(itemFromBuffer).isNotSameAs(item)
    }

    @Test
    fun `returns null when no item exists in buffer`() {
        val userId = 1L

        assertThat(buffer.takeIfTitleSet(userId)).isNull()
    }

    @Test
    fun `should put item into buffer`() {
        val userId = 1L
        val bodyText = "Some text....."
        val item = createItem(bodyText, userId)

        buffer.add(userId, item)

        buffer.setTitle(userId, bodyText)
        val itemFromBuffer = buffer.takeIfTitleSet(userId)!!
        assertThat(itemFromBuffer).isEqualTo(item)
    }

    @Test
    fun `should put items into buffer for different user`() {
        val userId1 = 1L
        val userId2 = 2L
        val bodyText1 = "Text about item$userId1"
        val bodyText2 = "Bla bla bla bla"
        val item1 = createItem(bodyText1, userId1)
        val item2 = createItem(bodyText2, userId2)

        buffer.add(userId1, item1)
        buffer.add(userId2, item2)

        buffer.setTitle(userId1, bodyText1)
        buffer.setTitle(userId2, bodyText2)
        val itemFromBuffer1 = buffer.takeIfTitleSet(userId1)!!
        val itemFromBuffer2 = buffer.takeIfTitleSet(userId2)!!
        assertThat(itemFromBuffer1).isEqualTo(item1)
        assertThat(itemFromBuffer2).isEqualTo(item2)
        assertThat(itemFromBuffer1).isNotEqualTo(itemFromBuffer2)
    }

    @Test
    fun `should throw exception when item already in buffer for this user`() {
        val userId = 1L
        val bodyText1 = "Text about item$userId"
        val item1 = createItem(bodyText1, userId)
        val bodyText2 = "Bla bla bla bla"
        val item2 = createItem(bodyText2, userId)
        buffer.add(userId, item1)

        assertThatThrownBy { buffer.add(userId, item2) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessage("Item for userId=$userId is already in the buffer")
    }

    @Test
    fun `should collect three photos from the same album while waiting for title`() {
        val userId = 1L
        val groupId = "album-123"

        assertThat(buffer.add(userId, createAlbumPhoto(userId, groupId, "photo-1"))).isTrue()
        assertThat(buffer.add(userId, createAlbumPhoto(userId, groupId, "photo-2"))).isFalse()
        assertThat(buffer.add(userId, createAlbumPhoto(userId, groupId, "photo-3", "Album caption"))).isFalse()

        buffer.setTitle(userId, "Album title")
        val pendingItem = buffer.takeIfTitleSet(userId)!!

        assertThat(pendingItem.attachments).hasSize(3)
        assertThat(pendingItem.attachments.map { it.position }).containsExactly(1, 2, 3)
        assertThat(pendingItem.attachments.map { it.mediaGroupId }).containsOnly(groupId)
        assertThat(pendingItem.bodyText).isEqualTo("Album caption")
        assertThat(pendingItem.contentType).isEqualTo(ContentType.MEDIA)
    }

    @Test
    fun `sets default title from caption and returns album id`() {
        val userId = 1L
        val groupId = "album-default-title"
        buffer.add(userId, createAlbumPhoto(userId, groupId, "photo-1", "Caption title\ncaption body"))

        assertThat(buffer.setDefaultTitle(userId)).isEqualTo(groupId)
        assertThat(buffer.takeIfTitleSet(userId)?.title).isEqualTo("Caption title")
    }

    @Test
    fun `should not merge photos from a different album`() {
        val userId = 1L
        buffer.add(userId, createAlbumPhoto(userId, "album-1", "photo-1"))

        assertThatThrownBy { buffer.add(userId, createAlbumPhoto(userId, "album-2", "photo-2")) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessage("Item for userId=$userId is already in the buffer")
    }

    @Test
    fun `only one concurrent add succeeds for the same user`() {
        val userId = 1L
        val workers = 20
        val ready = CountDownLatch(workers)
        val start = CountDownLatch(1)
        val pool = Executors.newFixedThreadPool(workers)

        try {
            val tasks = (1..workers).map { index ->
                pool.submit<Item?> {
                    ready.countDown()
                    start.await()

                    val item = createItem(bodyText = "text$index", userId = userId)

                    try {
                        if (buffer.add(userId, item)) item else null
                    } catch (_: IllegalStateException) {
                        null
                    }
                }
            }

            ready.await()
            start.countDown()

            val addedItems = tasks.mapNotNull { it.get() }
            buffer.setTitle(userId, "Concurrent title")
            val itemFromBuffer = buffer.takeIfTitleSet(userId)!!

            assertThat(addedItems).hasSize(1)
            assertThat(itemFromBuffer.title).isEqualTo("Concurrent title")
            assertThat(itemFromBuffer).isNotSameAs(addedItems.single())
        } finally {
            pool.shutdownNow()
        }
    }

    private fun createItem(bodyText: String, userId: Long): Item {
        val section = Section(
            title = "Test section",
            user = User(
                id = userId,
                username = "test-user",
                languageCode = "ru",
            ),
        )

        return Item(
            section = section,
            bodyText = bodyText,
            contentType = ContentType.TEXT,
        )
    }

    private fun createAlbumPhoto(userId: Long, groupId: String, fileId: String, caption: String? = null): Item {
        val item = Item(
            section = Section(
                title = "Test section",
                user = User(id = userId, username = "test-user", languageCode = "ru"),
            ),
            bodyText = caption,
            contentType = ContentType.MEDIA,
        )
        item.addAttachment(
            ItemAttachment(
                position = 1,
                mediaType = MediaType.PHOTO,
                telegramFileId = fileId,
                telegramFileUniqueId = fileId,
                mediaGroupId = groupId,
            ),
        )
        return item
    }
}
