package ru.yanin.stashbox.bot.message

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.inOrder
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.telegram.telegrambots.meta.api.methods.send.SendAudio
import org.telegram.telegrambots.meta.api.methods.send.SendDocument
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto
import org.telegram.telegrambots.meta.api.methods.send.SendVideo
import org.telegram.telegrambots.meta.api.methods.send.SendVideoNote
import org.telegram.telegrambots.meta.api.methods.send.SendVoice
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramMediaLimits
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.dto.MediaAttachmentDto

@Tag("unit")
class MediaMessageSenderTest {
    private val client = mock(TelegramClient::class.java)
    private val factory = mock(MessageFactory::class.java)
    private val sender = MediaMessageSender(client, factory, TelegramMediaLimits(1024, 10, 4096))

    @BeforeEach
    fun stubSentMedia() {
        val sent = mock(Message::class.java)
        doReturn(sent).`when`(client).execute(any(SendPhoto::class.java))
        doReturn(sent).`when`(client).execute(any(SendVideo::class.java))
        doReturn(sent).`when`(client).execute(any(SendVoice::class.java))
        doReturn(sent).`when`(client).execute(any(SendAudio::class.java))
        doReturn(sent).`when`(client).execute(any(SendDocument::class.java))
        doReturn(sent).`when`(client).execute(any(SendVideoNote::class.java))
    }

    @Test
    fun `sends each media type using its telegram method`() {
        MediaType.entries.forEach { sender.send("123", MediaAttachmentDto(it, "file-id")) }
        val photo = ArgumentCaptor.forClass(SendPhoto::class.java)
        val video = ArgumentCaptor.forClass(SendVideo::class.java)
        val voice = ArgumentCaptor.forClass(SendVoice::class.java)
        val audio = ArgumentCaptor.forClass(SendAudio::class.java)
        val document = ArgumentCaptor.forClass(SendDocument::class.java)
        val note = ArgumentCaptor.forClass(SendVideoNote::class.java)
        verify(client).execute(photo.capture())
        verify(client).execute(video.capture())
        verify(client).execute(voice.capture())
        verify(client).execute(audio.capture())
        verify(client).execute(document.capture())
        verify(client).execute(note.capture())
        assertThat(photo.value.chatId).isEqualTo("123")
        assertThat(video.value.chatId).isEqualTo("123")
        assertThat(voice.value.chatId).isEqualTo("123")
        assertThat(audio.value.chatId).isEqualTo("123")
        assertThat(document.value.chatId).isEqualTo("123")
        assertThat(note.value.chatId).isEqualTo("123")
    }

    @Test
    fun `sends text separately`() {
        val message = SendMessage.builder().chatId("123").text("Caption").build()
        `when`(factory.createTextItemMessage("123", "Caption")).thenReturn(message)
        doReturn(mock(Message::class.java)).`when`(client).execute(message)

        sender.send("123", MediaAttachmentDto(MediaType.VIDEO_NOTE, "file-id"))
        sender.sendText("123", "Caption")

        val order = inOrder(client)
        order.verify(client).execute(ArgumentCaptor.forClass(SendVideoNote::class.java).capture())
        order.verify(client).execute(message)
    }

    @Test
    fun `splits long text into telegram sized messages`() {
        val first = "a".repeat(4096)
        val second = "b"
        val firstMessage = SendMessage.builder().chatId("123").text(first).build()
        val secondMessage = SendMessage.builder().chatId("123").text(second).build()
        `when`(factory.createTextItemMessage("123", first)).thenReturn(firstMessage)
        `when`(factory.createTextItemMessage("123", second)).thenReturn(secondMessage)
        doReturn(mock(Message::class.java)).`when`(client).execute(firstMessage)
        doReturn(mock(Message::class.java)).`when`(client).execute(secondMessage)

        sender.sendText("123", first + second)

        val order = inOrder(client)
        order.verify(client).execute(firstMessage)
        order.verify(client).execute(secondMessage)
    }
}
