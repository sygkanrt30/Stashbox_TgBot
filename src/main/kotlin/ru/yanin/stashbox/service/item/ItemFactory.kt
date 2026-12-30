package ru.yanin.stashbox.service.item

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.domain.item.Item
import ru.yanin.stashbox.service.item.util.LinksPayloadMapper
import ru.yanin.stashbox.service.item.util.MessageContentTypeResolver
import ru.yanin.stashbox.service.item.util.TelegramMessageAttachmentFactory
import ru.yanin.stashbox.service.item.util.TelegramMessageLinkExtractor
import ru.yanin.stashbox.service.section.CurrentSectionService

@Component
class ItemFactory(
    private val currentSectionService: CurrentSectionService,
    private val attachmentFactory: TelegramMessageAttachmentFactory,
    private val linkExtractor: TelegramMessageLinkExtractor,
    private val contentTypeResolver: MessageContentTypeResolver,
    private val linksPayloadMapper: LinksPayloadMapper,
) {
    fun createFrom(userId: Long, update: Update): Item {
        val message = update.message
            ?: throw IllegalArgumentException("Update does not contain a message")
        val attachments = attachmentFactory.createFrom(message)
        val bodyText = message.text ?: message.caption
        val links = bodyText?.let {
            linkExtractor.extract(message, it)
        }.orEmpty()

        val item = Item(
            section = currentSectionService.getCurrentSection(userId),
            contentType = contentTypeResolver.resolve(bodyText, links, attachments.map { it.mediaType }),
            bodyText = bodyText,
            payload = linksPayloadMapper.linksToPayload(links),
        )
        attachments.forEach(item::addAttachment)
        return item
    }
}
