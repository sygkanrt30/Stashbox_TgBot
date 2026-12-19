package ru.yanin.stashbox.service.item.util

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.message.Message
import ru.yanin.stashbox.domain.item.ItemAttachment
import ru.yanin.stashbox.domain.item.MediaType

@Component
class TelegramMessageAttachmentFactory {
    private companion object {
        private const val START_POSITION = 1
    }

    fun createFrom(message: Message): List<ItemAttachment> = listOfNotNull(createAttachment(message))
        .onEach { attachment ->
            attachment.mediaGroupId = message.mediaGroupId
        }

    private fun createAttachment(message: Message): ItemAttachment? = when {
        message.hasPhoto() -> {
            val photo = message.photo.lastOrNull()
                ?: throw IllegalArgumentException("Photo message does not contain photo sizes")
            ItemAttachment(
                position = START_POSITION,
                mediaType = MediaType.PHOTO,
                telegramFileId = photo.fileId,
                telegramFileUniqueId = photo.fileUniqueId,
                fileSize = photo.fileSize?.toLong(),
                width = photo.width,
                height = photo.height,
            )
        }
        message.hasVideo() -> message.video.let { video ->
            ItemAttachment(
                position = START_POSITION,
                mediaType = MediaType.VIDEO,
                telegramFileId = video.fileId,
                telegramFileUniqueId = video.fileUniqueId,
                fileName = video.fileName,
                mimeType = video.mimeType,
                fileSize = video.fileSize,
                durationSeconds = video.duration,
                width = video.width,
                height = video.height,
            )
        }
        message.hasVoice() -> message.voice.let { voice ->
            ItemAttachment(
                position = START_POSITION,
                mediaType = MediaType.VOICE,
                telegramFileId = voice.fileId,
                telegramFileUniqueId = voice.fileUniqueId,
                mimeType = voice.mimeType,
                fileSize = voice.fileSize,
                durationSeconds = voice.duration,
            )
        }
        message.hasAudio() -> message.audio.let { audio ->
            ItemAttachment(
                position = START_POSITION,
                mediaType = MediaType.AUDIO,
                telegramFileId = audio.fileId,
                telegramFileUniqueId = audio.fileUniqueId,
                fileName = audio.fileName,
                mimeType = audio.mimeType,
                fileSize = audio.fileSize,
                durationSeconds = audio.duration,
            )
        }
        message.hasDocument() -> message.document.let { document ->
            ItemAttachment(
                position = START_POSITION,
                mediaType = MediaType.DOCUMENT,
                telegramFileId = document.fileId,
                telegramFileUniqueId = document.fileUniqueId,
                fileName = document.fileName,
                mimeType = document.mimeType,
                fileSize = document.fileSize,
            )
        }
        message.hasVideoNote() -> message.videoNote.let { videoNote ->
            ItemAttachment(
                position = START_POSITION,
                mediaType = MediaType.VIDEO_NOTE,
                telegramFileId = videoNote.fileId,
                telegramFileUniqueId = videoNote.fileUniqueId,
                fileSize = videoNote.fileSize?.toLong(),
                durationSeconds = videoNote.duration,
                width = videoNote.length,
                height = videoNote.length,
            )
        }
        else -> null
    }
}
