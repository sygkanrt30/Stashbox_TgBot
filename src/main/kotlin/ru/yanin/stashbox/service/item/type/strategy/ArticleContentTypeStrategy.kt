package ru.yanin.stashbox.service.item.type.strategy

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse
import ru.yanin.stashbox.service.item.ItemService

@Component
class ArticleContentTypeStrategy(
    private val itemService: ItemService,
) : ContentTypeStrategy {
    private companion object {
        private val log = LoggerFactory.getLogger(ArticleContentTypeStrategy::class.java)
    }

    override fun supports(contentType: ContentType): Boolean =
        contentType == ContentType.ARTICLE

    override fun handle(contentType: ContentType, userId: Long): ItemsByContentTypeResponse {
        val items = try {
            itemService.findAllByContentType(contentType, userId)
        } catch (e: Exception) {
            log.error("Error during getting items by $contentType for user with id=$userId", e)
            return ItemsByContentTypeResponse(withException = true)
        }
        return ItemsByContentTypeResponse(isArticle = true, items = items)
    }
}
