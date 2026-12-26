package ru.yanin.stashbox.service.item.type

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import ru.yanin.stashbox.domain.item.ContentType
import ru.yanin.stashbox.dto.ItemsByContentTypeResponse
import ru.yanin.stashbox.service.item.type.strategy.ContentTypeStrategy

@Tag("unit")
class ActionWithContentTypeResolverTest {
    @Test
    fun `uses first supporting strategy and returns its response`() {
        val unsupported = mock(ContentTypeStrategy::class.java)
        val supported = mock(ContentTypeStrategy::class.java)
        val later = mock(ContentTypeStrategy::class.java)
        val response = ItemsByContentTypeResponse(false, false, emptyList())
        `when`(unsupported.supports(ContentType.TEXT)).thenReturn(false)
        `when`(supported.supports(ContentType.TEXT)).thenReturn(true)
        `when`(supported.handle(ContentType.TEXT, USER_ID)).thenReturn(response)
        val resolver = ActionWithContentTypeResolver(listOf(unsupported, supported, later))

        assertThat(resolver.resolve(ContentType.TEXT, USER_ID)).isSameAs(response)

        verify(unsupported).supports(ContentType.TEXT)
        verify(supported).supports(ContentType.TEXT)
        verify(supported).handle(ContentType.TEXT, USER_ID)
        verifyNoInteractions(later)
        verifyNoMoreInteractions(unsupported, supported)
    }

    @Test
    fun `throws when no strategy supports the content type`() {
        val strategy = mock(ContentTypeStrategy::class.java)
        `when`(strategy.supports(ContentType.LINK)).thenReturn(false)
        val resolver = ActionWithContentTypeResolver(listOf(strategy))

        assertThatThrownBy { resolver.resolve(ContentType.LINK, USER_ID) }
            .isInstanceOf(NoSuchElementException::class.java)

        verify(strategy).supports(ContentType.LINK)
        verifyNoMoreInteractions(strategy)
    }

    private companion object {
        const val USER_ID = 42L
    }
}
