package ru.yanin.stashbox.bot.message

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.send.SendMediaGroup
import org.telegram.telegrambots.meta.api.objects.media.InputMedia
import org.telegram.telegrambots.meta.api.objects.media.InputMediaAudio
import org.telegram.telegrambots.meta.api.objects.media.InputMediaDocument
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto
import org.telegram.telegrambots.meta.api.objects.media.InputMediaVideo
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramMediaLimits
import ru.yanin.stashbox.domain.item.MediaType
import ru.yanin.stashbox.dto.MediaAttachmentDto
import ru.yanin.stashbox.dto.MediaItemDto
import ru.yanin.stashbox.service.item.TelegramItemMessageService

@Component
class MediaItemSender(
    private val telegramClient: TelegramClient,
    private val mediaSender: MediaMessageSender,
    private val limits: TelegramMediaLimits,
    private val itemMessageService: TelegramItemMessageService,
) {
    fun send(chatId: String, item: MediaItemDto) {
        val attachments = item.attachments
        if (attachments.isEmpty()) return
        val text = item.caption?.takeIf { it.isNotBlank() }
        val caption = text?.takeIf { it.length <= limits.captionLimit && attachments.first().mediaType != MediaType.VIDEO_NOTE }

        var start = 0
        while (start < attachments.size) {
            val family = familyOf(attachments[start].mediaType)
            var end = start + 1
            while (canExtendGroup(attachments, family, start, end)) {
                end++
            }

            val group = attachments.subList(start, end)
            val groupCaption = caption.takeIf { start == 0 }
            if (group.size == 1) {
                val sent = mediaSender.send(chatId, group.single(), groupCaption)
                itemMessageService.create(chatId.toLong(), sent.messageId, item.id)
            } else {
                val media = group.map(::toInputMedia)
                media.first().caption = groupCaption
                val sent = telegramClient.execute(SendMediaGroup.builder().chatId(chatId).medias(media).build())
                sent.forEach { itemMessageService.create(chatId.toLong(), it.messageId, item.id) }
            }
            start = end
        }
        if (text != null && caption == null) {
            mediaSender.sendText(chatId, text).forEach {
                itemMessageService.create(chatId.toLong(), it.messageId, item.id)
            }
        }
    }

    private fun canExtendGroup(attachments: List<MediaAttachmentDto>, family: Family?, start: Int, end: Int): Boolean =
        family != null &&
            end < attachments.size &&
            end - start < limits.groupLimit &&
            familyOf(attachments[end].mediaType) == family

    private fun familyOf(type: MediaType): Family? = when (type) {
        MediaType.PHOTO, MediaType.VIDEO -> Family.VISUAL
        MediaType.AUDIO -> Family.AUDIO
        MediaType.DOCUMENT -> Family.DOCUMENT
        MediaType.VOICE, MediaType.VIDEO_NOTE -> null
    }

    private fun toInputMedia(attachment: MediaAttachmentDto): InputMedia = when (attachment.mediaType) {
        MediaType.PHOTO -> InputMediaPhoto(attachment.telegramFileId)
        MediaType.VIDEO -> InputMediaVideo(attachment.telegramFileId)
        MediaType.AUDIO -> InputMediaAudio(attachment.telegramFileId)
        MediaType.DOCUMENT -> InputMediaDocument(attachment.telegramFileId)
        MediaType.VOICE, MediaType.VIDEO_NOTE -> error("This media type cannot be sent in a group")
    }

    private enum class Family { VISUAL, AUDIO, DOCUMENT }
}
