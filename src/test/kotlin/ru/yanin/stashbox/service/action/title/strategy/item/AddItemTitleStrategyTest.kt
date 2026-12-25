package ru.yanin.stashbox.service.action.title.strategy.item

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.service.item.ItemCreationService
import ru.yanin.stashbox.service.item.TitleCompletion
import ru.yanin.stashbox.service.state.State

class AddItemTitleStrategyTest {
    private val itemService = mock(ItemCreationService::class.java)
    private val strategy = AddItemTitleStrategy(itemService)

    @Test
    fun `supports only add item state`() {
        assertThat(strategy.supports(State.ADD_ITEM)).isTrue()
        assertThat(strategy.supports(State.IDLE)).isFalse()
    }

    @Test
    fun `responds after title completion`() {
        `when`(itemService.setTitle(42L, "Title")).thenReturn(TitleCompletion.SAVED)

        assertThat(strategy.handle("Title", 42L)).isEqualTo(MessageText.ITEM_SUCCESSFULLY_SAVED)
        verify(itemService).setTitle(42L, "Title")
    }

    @Test
    fun `responds when album saving is scheduled`() {
        `when`(itemService.setTitle(42L, "Title")).thenReturn(TitleCompletion.WAITING_FOR_ALBUM)

        assertThat(strategy.handle("Title", 42L)).isEqualTo(MessageText.ITEM_SUCCESSFULLY_SAVED)
    }
}
