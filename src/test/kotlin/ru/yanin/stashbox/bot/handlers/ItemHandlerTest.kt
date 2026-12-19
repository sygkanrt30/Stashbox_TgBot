package ru.yanin.stashbox.bot.handlers

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.mockito.Mockito.*
import org.mockito.Mockito.doThrow
import org.mockito.kotlin.any
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User
import org.telegram.telegrambots.meta.api.objects.chat.Chat
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.domain.ActionState
import ru.yanin.stashbox.service.item.ItemService
import ru.yanin.stashbox.service.item.scheduler.PendingItemScheduler
import ru.yanin.stashbox.service.section.CurrentSectionService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService
import kotlin.test.Test

@Tag("unit")
class ItemHandlerTest {
    private lateinit var stateService: StateService
    private lateinit var messageFactory: MessageFactory
    private lateinit var currentSectionService: CurrentSectionService
    private lateinit var telegramClient: TelegramClient
    private lateinit var itemService: ItemService
    private lateinit var pendingItemScheduler: PendingItemScheduler
    private lateinit var handler: ItemHandler

    @BeforeEach
    fun setup() {
        stateService = mock(StateService::class.java)
        messageFactory = mock(MessageFactory::class.java)
        currentSectionService = mock(CurrentSectionService::class.java)
        telegramClient = mock(TelegramClient::class.java)
        itemService = mock(ItemService::class.java)
        pendingItemScheduler = mock(PendingItemScheduler::class.java)
        handler = ItemHandler(stateService, messageFactory, currentSectionService, telegramClient, itemService, pendingItemScheduler, 30)
    }

    @Test
    fun `should handle regular text message`() {
        assertThat(handler.canHandle(createUpdate("This is a long item body with more than thirty characters"))).isTrue()
    }

    @Test
    fun `should not handle command message`() {
        assertThat(handler.canHandle(createUpdate("/start"))).isFalse()
    }

    @Test
    fun `should not handle update without message`() {
        assertThat(handler.canHandle(Update())).isFalse()
    }

    @Test
    fun `should save item and request its title when a section is selected`() {
        val update = createUpdate("item")
        val prompt = SendMessage.builder().chatId("456").text("Enter title").build()
        `when`(stateService.loadCurrentState(123L)).thenReturn(ActionState(123L, State.IDLE))
        `when`(itemService.addItemInBuffer(123L, update)).thenReturn(true)
        `when`(messageFactory.createEnterTitleItemManagementLevel("456")).thenReturn(prompt)

        val result = handler.handle(update)

        verify(currentSectionService).getCurrentSectionName(123L)
        verify(itemService).addItemInBuffer(123L, update)
        verify(stateService).updateState(123L, State.ADD_INFORMATION)
        assertThat(result).isSameAs(prompt)
    }

    @Test
    fun `should show sorry message when item is already in buffer`() {
        val update = createUpdate("item")
        val sorryMessage = SendMessage.builder().chatId("456").text("Sorry").build()
        `when`(stateService.loadCurrentState(123L)).thenReturn(ActionState(123L, State.IDLE))
        `when`(messageFactory.createMessageWithItemManagementKeyboard("456", MessageText.SORRY))
            .thenReturn(sorryMessage)
        doThrow(IllegalStateException("Item is already in buffer"))
            .`when`(itemService).addItemInBuffer(123L, update)

        val result = handler.handle(update)

        verify(currentSectionService).getCurrentSectionName(123L)
        verify(itemService).addItemInBuffer(123L, update)
        verify(stateService, never()).updateState(123L, State.ADD_INFORMATION)
        verify(messageFactory).createMessageWithItemManagementKeyboard("456", MessageText.SORRY)
        verify(messageFactory, never()).createEnterTitleItemManagementLevel(anyString())
        assertThat(result).isSameAs(sorryMessage)
    }

    @Test
    fun `should request section selection when idle and no section is selected`() {
        val update = createUpdate("item")
        val cancelMessage = SendMessage.builder().chatId("456").text("Canceled").build()
        val selectMessage = SendMessage.builder().chatId("456").text("Select section").build()
        `when`(stateService.loadCurrentState(123L)).thenReturn(ActionState(123L, State.IDLE))
        `when`(currentSectionService.getCurrentSectionName(123L)).thenThrow(IllegalStateException("No section"))
        `when`(messageFactory.createCancelSuccessMessageInSectionManagementLevel("456")).thenReturn(cancelMessage)
        `when`(messageFactory.createSelectSectionMessage("456", 123L)).thenReturn(selectMessage)

        val result = handler.handle(update)

        verify(telegramClient).execute(cancelMessage)
        verify(telegramClient).execute(selectMessage)
        verify(itemService, never()).addItemInBuffer(anyLong(), any())
        verify(messageFactory, never()).createEnterTitleItemManagementLevel(anyString())
        assertThat(result).isNull()
    }

    @Test
    fun `should save item without checking section when another action is active`() {
        val update = createUpdate("item")
        val prompt = SendMessage.builder().chatId("456").text("Enter title").build()
        `when`(stateService.loadCurrentState(123L)).thenReturn(ActionState(123L, State.ADD_INFORMATION))
        `when`(itemService.addItemInBuffer(123L, update)).thenReturn(true)
        `when`(messageFactory.createEnterTitleItemManagementLevel("456")).thenReturn(prompt)

        val result = handler.handle(update)

        verifyNoInteractions(currentSectionService)
        verify(itemService).addItemInBuffer(123L, update)
        verify(stateService, never()).updateState(123L, State.ADD_INFORMATION)
        assertThat(result).isSameAs(prompt)
    }

    private fun createUpdate(text: String): Update {
        val sender = User.builder().id(123L).firstName("Test").isBot(false).build()
        val chat = Chat.builder().id(456L).type("private").build()
        val message = Message.builder().messageId(1).from(sender).chat(chat).text(text).build()
        return Update().apply { setMessage(message) }
    }
}
