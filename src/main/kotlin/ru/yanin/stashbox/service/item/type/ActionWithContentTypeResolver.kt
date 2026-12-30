package ru.yanin.stashbox.service.item.type

import org.springframework.stereotype.Service
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse
import ru.yanin.stashbox.service.item.type.strategy.ContentTypeStrategy

@Service
class ActionWithContentTypeResolver(
    private val strategies: List<ContentTypeStrategy>,
) {
    fun resolve(contentType: ContentType, userId: Long): ItemsByContentTypeResponse {
        val strategy = strategies.first { it.supports(contentType) }
        return strategy.handle(contentType, userId)
    }
}
