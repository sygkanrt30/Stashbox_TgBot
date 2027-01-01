package ru.yanin.stashbox.bot.message

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.send.SendAudio
import org.telegram.telegrambots.meta.api.methods.send.SendDocument
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto
import org.telegram.telegrambots.meta.api.methods.send.SendVideo
import org.telegram.telegrambots.meta.api.methods.send.SendVideoNote
import org.telegram.telegrambots.meta.api.methods.send.SendVoice
import org.telegram.telegrambots.meta.api.objects.InputFile
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramMediaLimits
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.dto.MediaAttachmentDto

@Component
class MediaMessageSender(
    private val telegramClient: TelegramClient,
    private val messageFactory: MessageFactory,
    private val limits: TelegramMediaLimits,
) {
    fun send(chatId: String, item: MediaAttachmentDto, caption: String? = null): Message {
        val file = InputFile(item.telegramFileId)
        return when (item.mediaType) {
            MediaType.PHOTO -> telegramClient.execute(
                SendPhoto.builder().chatId(chatId).photo(file).caption(caption).build(),
            )
            MediaType.VIDEO -> telegramClient.execute(
                SendVideo.builder().chatId(chatId).video(file).caption(caption).build(),
            )
            MediaType.VOICE -> telegramClient.execute(
                SendVoice.builder().chatId(chatId).voice(file).caption(caption).build(),
            )
            MediaType.AUDIO -> telegramClient.execute(
                SendAudio.builder().chatId(chatId).audio(file).caption(caption).build(),
            )
            MediaType.DOCUMENT -> telegramClient.execute(
                SendDocument.builder().chatId(chatId).document(file).caption(caption).build(),
            )
            MediaType.VIDEO_NOTE -> telegramClient.execute(
                SendVideoNote.builder().chatId(chatId).videoNote(file).build(),
            )
        }
    }

    fun sendText(chatId: String, text: String): List<Message> =
        textChunks(text).map { telegramClient.execute(messageFactory.createTextItemMessage(chatId, it)) as Message }.toList()

    private fun textChunks(text: String): Sequence<String> = sequence {
        var start = 0
        while (start < text.length) {
            var end = minOf(start + limits.messageLimit, text.length)
            if (end < text.length && text[end - 1].isHighSurrogate() && text[end].isLowSurrogate()) end--
            yield(text.substring(start, end))
            start = end
        }
    }
}
