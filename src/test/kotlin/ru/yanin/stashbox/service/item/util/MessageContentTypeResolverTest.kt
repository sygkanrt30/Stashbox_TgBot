package ru.yanin.stashbox.service.item.util

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.telegram.telegrambots.meta.api.objects.MessageEntity
import org.telegram.telegrambots.meta.api.objects.message.Message
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.domain.item.MediaType

@Tag("unit")
class MessageContentTypeResolverTest {
    private val resolver = MessageContentTypeResolver(maxLinkCaptionLength = 200, minArticleTextLength = 120)
    private val linkExtractor = TelegramMessageLinkExtractor()

    @Test
    fun `classifies a bare url as link`() {
        val message = createMessage("https://example.com/article")

        val result = resolve(message, message.text, hasAttachments = false)

        assertThat(result).isEqualTo(ContentType.LINK)
    }

    @Test
    fun `classifies a url with a short caption as link`() {
        val message = createMessage("Read this: https://example.com/article")

        val result = resolve(message, message.text, hasAttachments = false)

        assertThat(result).isEqualTo(ContentType.LINK)
    }

    @Test
    fun `classifies a hidden text link as link and extracts its target`() {
        val label = "Read article"
        val target = "https://example.com/article"
        val entity = MessageEntity.builder()
            .type("text_link")
            .offset(0)
            .length(label.length)
            .url(target)
            .build()
        val message = Message.builder()
            .messageId(1)
            .text(label)
            .entities(listOf(entity))
            .build()

        val links = linkExtractor.extract(message, label)
        val result = resolver.resolve(label, links, emptyList())

        assertThat(result).isEqualTo(ContentType.LINK)
        assertThat(links).hasSize(1)
        assertThat(links.single().url).isEqualTo(target)
    }

    @Test
    fun `classifies a long description with a url as article`() {
        val description = "An article description. ".repeat(12)
        val message = createMessage("$description https://example.com/article")

        val result = resolve(message, message.text, hasAttachments = false)

        assertThat(result).isEqualTo(ContentType.ARTICLE)
    }

    @Test
    fun `classifies text without a url as text`() {
        val message = createMessage("A regular message")

        val result = resolve(message, message.text, hasAttachments = false)

        assertThat(result).isEqualTo(ContentType.TEXT)
    }

    @Test
    fun `classifies photos and videos with or without short captions`() {
        val message = createMessage("Photo caption")

        for (media in listOf(MediaType.PHOTO, MediaType.VIDEO)) {
            assertThat(resolver.resolve(null, emptyList(), listOf(media))).isEqualTo(ContentType.MEDIA)
            assertThat(resolver.resolve(message.text, emptyList(), listOf(media))).isEqualTo(ContentType.MEDIA)
        }
    }

    @Test
    fun `classifies a single photo with structured text and a link as article`() {
        val message = createMessage(
            "The first paragraph explains how the application works.\n\n" +
                "The second paragraph describes the problem and its solution.\n" +
                "Read the article: https://example.com/article",
        )
        val links = linkExtractor.extract(message, message.text)
        assertThat(resolver.resolve(message.text, links, listOf(MediaType.PHOTO))).isEqualTo(ContentType.ARTICLE)
        assertThat(resolver.resolve(message.text, links, listOf(MediaType.VIDEO))).isEqualTo(ContentType.MEDIA)
        assertThat(resolver.resolve(message.text, links, listOf(MediaType.PHOTO, MediaType.PHOTO)))
            .isEqualTo(ContentType.MEDIA)
    }

    @Test
    fun `keeps long photo captions without article structure as media`() {
        val message = createMessage("A long caption. ".repeat(30) + "https://example.com/photo")
        val links = linkExtractor.extract(message, message.text)
        assertThat(resolver.resolve(message.text, links, listOf(MediaType.PHOTO))).isEqualTo(ContentType.MEDIA)
    }

    @Test
    fun `keeps structured photo captions without a link as media`() {
        val text = "The first paragraph describes the photo in detail.\n\n" +
            "The second paragraph gives additional context for the photo."
        assertThat(resolver.resolve(text, emptyList(), listOf(MediaType.PHOTO))).isEqualTo(ContentType.MEDIA)
    }

    @Test
    fun `classifies mixed albums and other attachments`() {
        assertThat(resolver.resolve(null, emptyList(), listOf(MediaType.PHOTO, MediaType.PHOTO)))
            .isEqualTo(ContentType.MEDIA)
        assertThat(resolver.resolve(null, emptyList(), listOf(MediaType.PHOTO, MediaType.VIDEO)))
            .isEqualTo(ContentType.MEDIA)
        assertThat(resolver.resolve("caption", emptyList(), listOf(MediaType.DOCUMENT)))
            .isEqualTo(ContentType.MEDIA)
    }

    private fun resolve(message: Message, text: String?, hasAttachments: Boolean): ContentType =
        resolver.resolve(
            text,
            text?.let { linkExtractor.extract(message, it) }.orEmpty(),
            if (hasAttachments) listOf(MediaType.PHOTO) else emptyList(),
        )

    private fun createMessage(text: String): Message = Message.builder()
        .messageId(1)
        .text(text)
        .build()
}
