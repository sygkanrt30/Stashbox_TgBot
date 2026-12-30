package ru.yanin.stashbox.bot.handlers.action.item

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.chat.Chat
import org.telegram.telegrambots.meta.api.objects.message.Message
import ru.yanin.stashbox.bot.handlers.action.Action
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.item.ItemCreationService
import ru.yanin.stashbox.service.item.TitleCompletion

class SkipTitleForItemActionHandlerTest {
    private val itemService = mock(ItemCreationService::class.java)
    private val messageFactory = mock(MessageFactory::class.java)
    private val handler = SkipTitleForItemActionHandler(itemService, messageFactory)

    @Test
    fun `matches skip title action`() {
        assertThat(handler.canHandle(update(Action.SKIP_TITLE_FOR_ITEM.txt))).isTrue()
        assertThat(handler.canHandle(update("other"))).isFalse()
    }

    @Test
    fun `saves single item after assigning default title`() {
        val update = update(Action.SKIP_TITLE_FOR_ITEM.txt)
        val response = SendMessage.builder().chatId("10").text("saved").build()
        `when`(itemService.skipTitle(1L)).thenReturn(TitleCompletion.SAVED)
        `when`(messageFactory.createMessageWithItemManagementKeyboard("10", MessageText.ITEM_SUCCESSFULLY_SAVED))
            .thenReturn(response)

        assertThat(handler.handle(update)).isSameAs(response)
        verify(itemService).skipTitle(1L)
    }

    @Test
    fun `schedules album save after assigning default title`() {
        val update = update(Action.SKIP_TITLE_FOR_ITEM.txt)
        `when`(itemService.skipTitle(1L)).thenReturn(TitleCompletion.WAITING_FOR_ALBUM)
        `when`(messageFactory.createMessageWithItemManagementKeyboard("10", MessageText.ITEM_SUCCESSFULLY_SAVED))
            .thenReturn(SendMessage.builder().chatId("10").text("saved").build())

        handler.handle(update)

        verify(itemService).skipTitle(1L)
    }

    private fun update(text: String): Update {
        val user = User.builder().id(1L).firstName("Test").isBot(false).build()
        val chat = Chat.builder().id(10L).type("private").build()
        val message = Message.builder().messageId(1).from(user).chat(chat).text(text).build()
        return Update().apply { setMessage(message) }
    }
}
