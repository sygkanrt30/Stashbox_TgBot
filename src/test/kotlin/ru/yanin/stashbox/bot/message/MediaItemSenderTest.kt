package ru.yanin.stashbox.bot.message

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.inOrder
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.telegram.telegrambots.meta.api.methods.send.SendMediaGroup
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramMediaLimits
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.dto.MediaAttachmentDto
import ru.yanin.stashbox.dto.MediaItemDto
import ru.yanin.stashbox.service.item.TelegramItemMessageService
import java.util.UUID

@Tag("unit")
class MediaItemSenderTest {
    private val client = mock(TelegramClient::class.java)
    private val singleSender = mock(MediaMessageSender::class.java)
    private val mappings = mock(TelegramItemMessageService::class.java)
    private val sender = MediaItemSender(client, singleSender, TelegramMediaLimits(1024, 10, 4096), mappings)

    @Test
    fun `sends visual album in order with one caption`() {
        val item = MediaItemDto(
            UUID.randomUUID(),
            "Caption",
            listOf(MediaAttachmentDto(MediaType.PHOTO, "photo"), MediaAttachmentDto(MediaType.VIDEO, "video")),
        )

        val first = sentMessage(10)
        val second = sentMessage(11)
        doReturn(listOf(first, second)).`when`(client).execute(org.mockito.ArgumentMatchers.any(SendMediaGroup::class.java))
        sender.send("123", item)

        val group = ArgumentCaptor.forClass(SendMediaGroup::class.java)
        verify(client).execute(group.capture())
        assertThat(group.value.medias.map { it.media }).containsExactly("photo", "video")
        assertThat(group.value.medias.map { it.caption }).containsExactly("Caption", null)
        verify(mappings).create(123L, 10, item.id)
        verify(mappings).create(123L, 11, item.id)
    }

    @Test
    fun `splits albums larger than ten and sends caption once`() {
        val attachments = (1..11).map { MediaAttachmentDto(MediaType.PHOTO, "photo-$it") }
        val item = MediaItemDto(UUID.randomUUID(), "Caption", attachments)
        doReturn(listOf(sentMessage(10))).`when`(client).execute(org.mockito.ArgumentMatchers.any(SendMediaGroup::class.java))
        doReturn(sentMessage(11)).`when`(singleSender).send("123", attachments.last(), null)
        sender.send("123", item)

        val group = ArgumentCaptor.forClass(SendMediaGroup::class.java)
        verify(client).execute(group.capture())
        assertThat(group.value.medias).hasSize(10)
        verify(singleSender).send("123", attachments.last(), null)
        verify(mappings).create(123L, 10, item.id)
        verify(mappings).create(123L, 11, item.id)
    }

    @Test
    fun `sends long caption separately after attachments`() {
        val attachment = MediaAttachmentDto(MediaType.VIDEO_NOTE, "note")
        val text = "a".repeat(1025)
        val item = MediaItemDto(UUID.randomUUID(), text, listOf(attachment))
        doReturn(sentMessage(10)).`when`(singleSender).send("123", attachment, null)
        doReturn(listOf(sentMessage(11), sentMessage(12))).`when`(singleSender).sendText("123", text)
        sender.send("123", item)

        val order = inOrder(singleSender)
        order.verify(singleSender).send("123", attachment, null)
        order.verify(singleSender).sendText("123", text)
        verify(mappings).create(123L, 10, item.id)
        verify(mappings).create(123L, 11, item.id)
        verify(mappings).create(123L, 12, item.id)
    }

    private fun sentMessage(id: Int): Message = mock(Message::class.java).also {
        doReturn(id).`when`(it).messageId
    }
}
