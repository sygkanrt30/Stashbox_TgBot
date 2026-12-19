package ru.yanin.stashbox.service.item.util

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.JsonNodeFactory
import com.fasterxml.jackson.databind.node.ObjectNode
import org.springframework.stereotype.Component

@Component
class LinksPayloadMapper {
    fun linksToPayload(links: List<MessageLink>): ObjectNode = JsonNodeFactory.instance.objectNode().apply {
        if (links.isNotEmpty()) {
            val linkNodes = putArray("links")
            links.forEach { link ->
                linkNodes.addObject()
                    .put("url", link.url)
                    .put("text", link.displayedText)
            }
        }
    }

    fun linksFromPayload(payload: JsonNode, bodyText: String): List<MessageLink> {
        val linksNode = payload.path("links")
        if (!linksNode.isArray) return emptyList()

        var searchFrom = 0

        return linksNode.mapNotNull { linkNode ->
            val url = linkNode.path("url")
                .takeIf { it.isTextual }
                ?.asText()
                ?: return@mapNotNull null

            val displayedText = linkNode.path("text")
                .takeIf { it.isTextual }
                ?.asText()
                ?: return@mapNotNull null

            val start = bodyText.indexOf(displayedText, searchFrom)
            if (start < 0) return@mapNotNull null

            val end = start + displayedText.length
            searchFrom = end

            MessageLink(
                url = url,
                displayedText = displayedText,
                startOffset = start,
                endOffsetExclusive = end,
            )
        }
    }
}
