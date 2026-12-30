package ru.yanin.stashbox.bot.message

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.inOrder
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.telegram.telegrambots.meta.api.methods.send.SendMediaGroup
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramMediaLimits
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.dto.MediaAttachmentDto
import ru.yanin.stashbox.dto.MediaItemDto
import java.util.UUID

@Tag("unit")
class MediaItemSenderTest {
    private val client = mock(TelegramClient::class.java)
    private val singleSender = mock(MediaMessageSender::class.java)
    private val sender = MediaItemSender(client, singleSender, TelegramMediaLimits(1024, 10, 4096))

    @Test
    fun `sends visual album in order with one caption`() {
        val item = MediaItemDto(
            UUID.randomUUID(),
            "Caption",
            listOf(MediaAttachmentDto(MediaType.PHOTO, "photo"), MediaAttachmentDto(MediaType.VIDEO, "video")),
        )

        sender.send("123", item)

        val group = ArgumentCaptor.forClass(SendMediaGroup::class.java)
        verify(client).execute(group.capture())
        assertThat(group.value.medias.map { it.media }).containsExactly("photo", "video")
        assertThat(group.value.medias.map { it.caption }).containsExactly("Caption", null)
    }

    @Test
    fun `splits albums larger than ten and sends caption once`() {
        val attachments = (1..11).map { MediaAttachmentDto(MediaType.PHOTO, "photo-$it") }
        sender.send("123", MediaItemDto(UUID.randomUUID(), "Caption", attachments))

        val group = ArgumentCaptor.forClass(SendMediaGroup::class.java)
        verify(client).execute(group.capture())
        assertThat(group.value.medias).hasSize(10)
        verify(singleSender).send("123", attachments.last(), null)
    }

    @Test
    fun `sends long caption separately after attachments`() {
        val attachment = MediaAttachmentDto(MediaType.VIDEO_NOTE, "note")
        val text = "a".repeat(1025)
        sender.send("123", MediaItemDto(UUID.randomUUID(), text, listOf(attachment)))

        val order = inOrder(singleSender)
        order.verify(singleSender).send("123", attachment, null)
        order.verify(singleSender).sendText("123", text)
    }
}
