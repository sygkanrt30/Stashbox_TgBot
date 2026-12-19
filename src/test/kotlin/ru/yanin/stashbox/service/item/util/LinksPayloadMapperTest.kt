package ru.yanin.stashbox.service.item.util

import com.fasterxml.jackson.databind.node.JsonNodeFactory
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class LinksPayloadMapperTest {
    private val mapper = LinksPayloadMapper()

    @Test
    fun `maps links from payload and finds their offsets in message text`() {
        val bodyText = "Read this https://example.com and this https://example.org"
        val links = listOf(
            MessageLink("https://example.com", "https://example.com", 10, 29),
            MessageLink("https://example.org", "https://example.org", 39, bodyText.length),
        )

        val restored = mapper.linksFromPayload(mapper.linksToPayload(links), bodyText)

        assertThat(restored).containsExactlyElementsOf(links)
    }

    @Test
    fun `returns empty list if payload has no links array`() {
        assertThat(mapper.linksFromPayload(JsonNodeFactory.instance.objectNode(), "text")).isEmpty()
    }

    @Test
    fun `skips malformed payload link entries`() {
        val payload = JsonNodeFactory.instance.objectNode().putArray("links")
            .addObject()
            .put("url", "https://example.com")

        assertThat(mapper.linksFromPayload(payload, "text")).isEmpty()
    }
}
