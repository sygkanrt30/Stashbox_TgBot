package ru.yanin.stashbox.bot.routing.filtration.filters

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.telegram.telegrambots.meta.api.objects.CallbackQuery
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User

@Tag("unit")
class IsBotFilterTest {
    private val filter = IsBotFilter()

    @Test
    fun `filter accepts callback query from a human user`() {
        val sender = mock(User::class.java)
        `when`(sender.isBot).thenReturn(false)
        val callbackQuery = mock(CallbackQuery::class.java)
        `when`(callbackQuery.from).thenReturn(sender)
        val update = Update().apply { setCallbackQuery(callbackQuery) }

        assertThat(filter.filter(update)).isTrue()
    }

    @Test
    fun `filter rejects callback query from a bot`() {
        val sender = mock(User::class.java)
        `when`(sender.isBot).thenReturn(true)
        val callbackQuery = mock(CallbackQuery::class.java)
        `when`(callbackQuery.from).thenReturn(sender)
        val update = Update().apply { setCallbackQuery(callbackQuery) }

        assertThat(filter.filter(update)).isFalse()
    }
}
