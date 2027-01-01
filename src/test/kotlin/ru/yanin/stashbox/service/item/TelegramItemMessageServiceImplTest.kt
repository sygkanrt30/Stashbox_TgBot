package ru.yanin.stashbox.service.item

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import ru.yanin.stashbox.domain.item.TelegramItemMessage
import ru.yanin.stashbox.domain.item.TelegramItemMessageId
import ru.yanin.stashbox.repository.item.TelegramItemMessageRepository
import java.util.Optional
import java.util.UUID

@Tag("unit")
class TelegramItemMessageServiceImplTest {
    private val repository = mock(TelegramItemMessageRepository::class.java)
    private val service = TelegramItemMessageServiceImpl(repository)
    private val id = TelegramItemMessageId(123L, 10)
    private val itemId = UUID.randomUUID()

    @Test
    fun `creates and returns mapping`() {
        val mapping = TelegramItemMessage(id, itemId)
        `when`(repository.insertIfAbsent(123L, 10, itemId.toString())).thenReturn(1)
        `when`(repository.findById(id)).thenReturn(Optional.of(mapping))

        assertThat(service.create(123L, 10, itemId)).isSameAs(mapping)
        verify(repository).insertIfAbsent(123L, 10, itemId.toString())
        verify(repository).findById(id)
    }

    @Test
    fun `returns existing mapping for repeated creation`() {
        val mapping = TelegramItemMessage(id, itemId)
        `when`(repository.insertIfAbsent(123L, 10, itemId.toString())).thenReturn(0)
        `when`(repository.findById(id)).thenReturn(Optional.of(mapping))

        assertThat(service.create(123L, 10, itemId)).isSameAs(mapping)
    }

    @Test
    fun `rejects mapping to a different item`() {
        val existing = TelegramItemMessage(id, UUID.randomUUID())
        `when`(repository.findById(id)).thenReturn(Optional.of(existing))

        assertThatThrownBy { service.create(123L, 10, itemId) }
            .isInstanceOf(IllegalStateException::class.java)
    }

    @Test
    fun `find returns mapping or null`() {
        val mapping = TelegramItemMessage(id, itemId)
        `when`(repository.findById(id)).thenReturn(Optional.of(mapping), Optional.empty())

        assertThat(service.find(123L, 10)).isSameAs(mapping)
        assertThat(service.find(123L, 10)).isNull()
    }

    @Test
    fun `delete reports whether mapping existed`() {
        `when`(repository.deleteMapping(123L, 10)).thenReturn(1, 0)

        assertThat(service.delete(123L, 10)).isTrue()
        assertThat(service.delete(123L, 10)).isFalse()
    }
}
