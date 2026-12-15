package ru.yanin.stashbox.service.item.util

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.MessageEntity
import org.telegram.telegrambots.meta.api.objects.message.Message

data class MessageLink(
    val url: String,
    val displayedText: String,
    val startOffset: Int,
    val endOffsetExclusive: Int,
)

@Component
class TelegramMessageLinkExtractor {
    private companion object {
        private val log = LoggerFactory.getLogger(TelegramMessageLinkExtractor::class.java)
        const val URL_ENTITY = "url"
        const val TEXT_LINK_ENTITY = "text_link"
        val URL_REGEX = Regex("(?i)\\b(?:https?://|www\\.)[^\\s<>]+")
        val TRAILING_URL_PUNCTUATION = charArrayOf('.', ',', ';', ':', '!', '?', ')', ']', '}')
    }

    fun extract(message: Message, bodyText: String): List<MessageLink> {
        val entityLinks = extractEntityLinks(selectEntities(message), bodyText)
        val visibleUrlLinks = extractVisibleUrls(bodyText)
            .filterNot {
                visibleLink -> entityLinks.any {
                    entityLink -> visibleLink.overlaps(entityLink)
                }
            }
        return (entityLinks + visibleUrlLinks).sortedBy(MessageLink::startOffset)
    }

    private fun selectEntities(message: Message): List<MessageEntity> =
        if (message.text != null) {
            message.entities.orEmpty()
        } else {
            message.captionEntities.orEmpty()
        }

    private fun extractEntityLinks(entities: List<MessageEntity>, bodyText: String) =
        entities.mapNotNull { entity ->
            val start = entity.offset
            val length = entity.length
            val end = start + length
            if (!isValidRange(start, end, bodyText.length)) {
                log.debug(
                    "Skipping Telegram link entity with invalid range; type={}, offset={}, length={}, textLength={}",
                    entity.type,
                    start,
                    length,
                    bodyText.length,
                )
                return@mapNotNull null
            }

            val displayedText = bodyText.substring(start, end)
            val url = extractEntityUrl(entity.type, entity.url, displayedText)
                ?: run {
                    if (entity.type == TEXT_LINK_ENTITY) {
                        log.debug("Skipping Telegram text-link entity without target; offset={}", start)
                    }
                    return@mapNotNull null
                }
            MessageLink(url, displayedText, start, end)
        }

    private fun isValidRange(start: Int, end: Int, textLength: Int): Boolean =
        start in 0..<end && end <= textLength

    private fun extractEntityUrl(type: String?, entityUrl: String?, displayedText: String): String? = when (type) {
        URL_ENTITY -> displayedText
        TEXT_LINK_ENTITY -> entityUrl
        else -> null
    }

    private fun extractVisibleUrls(bodyText: String): List<MessageLink> =
        URL_REGEX.findAll(bodyText)
            .mapNotNull { match ->
                val url = match.value.trimEnd(*TRAILING_URL_PUNCTUATION)
                if (url.isEmpty()) return@mapNotNull null

                val start = match.range.first
                MessageLink(url, url, start, start + url.length)
            }.toList()

    private fun MessageLink.overlaps(other: MessageLink): Boolean =
        startOffset < other.endOffsetExclusive && endOffsetExclusive > other.startOffset
}
