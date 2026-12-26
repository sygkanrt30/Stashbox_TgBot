package ru.yanin.stashbox.service.item.type.strategy

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemTextContentTypeDto
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse
import ru.yanin.stashbox.service.item.ItemService
import java.util.UUID

@Tag("unit")
class TextContentTypeStrategyTest {
    private lateinit var itemService: ItemService
    private lateinit var strategy: TextContentTypeStrategy

    @BeforeEach
    fun setUp() {
        itemService = mock(ItemService::class.java)
        strategy = TextContentTypeStrategy(itemService)
    }

    @Test
    fun `supports text link and article types only`() {
        val supported = setOf(ContentType.TEXT, ContentType.LINK, ContentType.ARTICLE)

        ContentType.entries.forEach { contentType ->
            assertThat(strategy.supports(contentType)).describedAs("supports %s", contentType)
                .isEqualTo(contentType in supported)
        }

        verifyNoInteractions(itemService)
    }

    @Test
    fun `returns items from service without error or media message`() {
        val items = listOf(
            ItemTextContentTypeDto(UUID.randomUUID(), UUID.randomUUID(), "First"),
            ItemTextContentTypeDto(UUID.randomUUID(), UUID.randomUUID(), "Second"),
        )
        `when`(itemService.findAllByContentType(ContentType.TEXT, USER_ID)).thenReturn(items)

        val result = strategy.handle(ContentType.TEXT, USER_ID)

        assertThat(result).isEqualTo(ItemsByContentTypeResponse(false, false, items))
        verify(itemService).findAllByContentType(ContentType.TEXT, USER_ID)
        verifyNoMoreInteractions(itemService)
    }

    @Test
    fun `returns empty successful response when service finds no items`() {
        `when`(itemService.findAllByContentType(ContentType.LINK, USER_ID)).thenReturn(emptyList())

        val result = strategy.handle(ContentType.LINK, USER_ID)

        assertThat(result).isEqualTo(ItemsByContentTypeResponse(false, false, emptyList()))
        verify(itemService).findAllByContentType(ContentType.LINK, USER_ID)
        verifyNoMoreInteractions(itemService)
    }

    @Test
    fun `returns error response when service throws`() {
        `when`(itemService.findAllByContentType(ContentType.ARTICLE, USER_ID))
            .thenThrow(IllegalStateException("No current section"))

        val result = strategy.handle(ContentType.ARTICLE, USER_ID)

        assertThat(result).isEqualTo(ItemsByContentTypeResponse(false, true, emptyList()))
        verify(itemService).findAllByContentType(ContentType.ARTICLE, USER_ID)
        verifyNoMoreInteractions(itemService)
    }

    private companion object {
        const val USER_ID = 42L
    }
}
