package ru.yanin.stashbox.service.item

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import ru.yanin.stashbox.domain.Section
import ru.yanin.stashbox.domain.User
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.domain.item.ItemAttachment
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.service.item.util.LinksPayloadMapper
import ru.yanin.stashbox.service.item.util.MessageLink

class DefaultTitleResolverTest {
    private val linksPayloadMapper = LinksPayloadMapper()
    private val resolver = DefaultTitleResolver(linksPayloadMapper)

    @Test
    fun `uses first line for text`() {
        assertThat(resolver.resolve(item(ContentType.TEXT, "  First line  \nsecond line")))
            .isEqualTo("First line")
    }

    @Test
    fun `uses first caption line for photo or video`() {
        listOf(MediaType.PHOTO, MediaType.VIDEO).forEach { mediaType ->
            val item = item(ContentType.MIXED, "Caption line\nmore")
            item.addAttachment(ItemAttachment(position = 0, mediaType = mediaType))
            assertThat(resolver.resolve(item)).isEqualTo("Caption line")
        }
    }

    @Test
    fun `returns empty title for voice and video note`() {
        listOf(MediaType.VOICE, MediaType.VIDEO_NOTE).forEach { mediaType ->
            val item = item(ContentType.MIXED, "Not a title")
            item.addAttachment(ItemAttachment(position = 0, mediaType = mediaType))
            assertThat(resolver.resolve(item)).isEmpty()
        }
    }

    @Test
    fun `removes link label before choosing first title line`() {
        val bodyText = "Read the article\nhttps://example.com"
        val item = item(ContentType.ARTICLE, bodyText).apply {
            payload = linksPayloadMapper.linksToPayload(
                listOf(
                    MessageLink(
                        url = "https://example.com",
                        displayedText = "https://example.com",
                        startOffset = bodyText.indexOf("https://example.com"),
                        endOffsetExclusive = bodyText.length,
                    ),
                ),
            )
        }

        assertThat(resolver.resolve(item)).isEqualTo("Read the article")
    }

    @Test
    fun `caps default title at 255 characters`() {
        val longLine = "x".repeat(300)

        assertThat(resolver.resolve(item(ContentType.TEXT, longLine)))
            .hasSize(255)
            .isEqualTo(longLine.take(255))
    }

    @Test
    fun `returns empty title for mixed content without photo or video attachments`() {
        assertThat(resolver.resolve(item(ContentType.MIXED, "Voice caption"))).isEmpty()
    }

    private fun item(type: ContentType, body: String?) = Item(
        section = Section(title = "section", user = User(id = 1L, username = "user", languageCode = "ru")),
        contentType = type,
        bodyText = body,
    )
}
