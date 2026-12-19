package ru.yanin.stashbox.service.action.title.strategy.item

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.service.item.ItemService
import ru.yanin.stashbox.service.item.scheduler.PendingItemScheduler

class AddItemTitleStrategyTest {
    private val itemService = mock(ItemService::class.java)
    private val scheduler = mock(PendingItemScheduler::class.java)
    private val strategy = AddItemTitleStrategy(itemService, scheduler)

    @Test
    fun `supports only add information state`() {
        assertThat(strategy.supports(ru.yanin.stashbox.service.state.State.ADD_INFORMATION)).isTrue()
        assertThat(strategy.supports(ru.yanin.stashbox.service.state.State.IDLE)).isFalse()
    }

    @Test
    fun `sets title and saves single item immediately`() {
        `when`(itemService.setTitle(USER_ID, TITLE)).thenReturn(null)
        `when`(itemService.saveItemIfTitleAlreadyAdded(USER_ID)).thenReturn(true)

        assertThat(strategy.handle(TITLE, USER_ID)).isEqualTo(MessageText.ITEM_SUCCESSFULLY_SAVED)

        verify(itemService).setTitle(USER_ID, TITLE)
        verify(itemService).saveItemIfTitleAlreadyAdded(USER_ID)
        verifyNoInteractions(scheduler)
    }

    @Test
    fun `sets title and schedules saving for an album`() {
        `when`(itemService.setTitle(USER_ID, TITLE)).thenReturn(ALBUM_ID)

        assertThat(strategy.handle(TITLE, USER_ID)).isEqualTo(MessageText.ITEM_SUCCESSFULLY_SAVED)

        verify(scheduler).schedule(eq(USER_ID), eq(ALBUM_ID), any())
        verify(itemService, never()).saveItemIfTitleAlreadyAdded(USER_ID)
    }

    private companion object {
        const val USER_ID = 42L
        const val TITLE = "Item title"
        const val ALBUM_ID = "album-42"
    }
}
