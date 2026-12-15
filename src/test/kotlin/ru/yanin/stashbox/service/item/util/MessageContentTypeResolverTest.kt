package ru.yanin.stashbox.service.item.util

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.telegram.telegrambots.meta.api.objects.MessageEntity
import org.telegram.telegrambots.meta.api.objects.message.Message
import ru.yanin.stashbox.domain.item.ContentType

@Tag("unit")
class MessageContentTypeResolverTest {
    private val resolver = MessageContentTypeResolver(maxLinkCaptionLength = 200)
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
        val result = resolver.resolve(label, links, hasAttachments = false)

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
    fun `classifies media and media with caption separately`() {
        val message = createMessage("Photo caption")

        assertThat(resolve(message, null, hasAttachments = true)).isEqualTo(ContentType.MEDIA)
        assertThat(resolve(message, message.text, hasAttachments = true)).isEqualTo(ContentType.MIXED)
    }

    private fun resolve(message: Message, text: String?, hasAttachments: Boolean): ContentType =
        resolver.resolve(text, text?.let { linkExtractor.extract(message, it) }.orEmpty(), hasAttachments)

    private fun createMessage(text: String): Message = Message.builder()
        .messageId(1)
        .text(text)
        .build()
}
