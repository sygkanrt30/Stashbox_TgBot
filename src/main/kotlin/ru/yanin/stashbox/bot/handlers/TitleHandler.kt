package ru.yanin.stashbox.bot.handlers

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.message.Message
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.handlers.action.Action
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.dto.ActionWithTitleResponse
import ru.yanin.stashbox.service.action.title.TitleActionService

@Component
class TitleHandler(
    @Value($$"${validation.title.lenght.max}") private val titleMaxLength: Int,
    @Value($$"${request.mapping.choose-item.char}") private val dot: String,
    private val titleActionService: TitleActionService,
    private val telegramClient: TelegramClient,
    private val messageFactory: MessageFactory,
) : TelegramUpdateHandler {
    override fun canHandle(update: Update): Boolean {
        if (update.hasMessage() && update.message.hasText()) {
            val text = update.message.text.trim()
            if (text.length <= titleMaxLength && text !in Action.entries.map { it.txt } && text != dot) {
                return true
            }
        }
        return false
    }

    override fun handle(update: Update): BotApiMethod<*>? {
        val message = update.message
        val response = titleActionService.handleTitle(message.text.trim(), message.from.id)
        when {
            response.isActionWithSection && response.answerMessage != null -> sendAnswerForActionWithSection(response, message)
            response.isActionWithItem && response.answerMessage != null -> sendAnswerForActionWithItem(response, message)
        }
        return null
    }

    private fun sendAnswerForActionWithSection(response: ActionWithTitleResponse, message: Message) {
        val chatId = message.chatId.toString()
        telegramClient.execute(
            messageFactory.createMessageWithSectionManagementKeyboard(
                chatId,
                response.answerMessage!!,
            ),
        )
        telegramClient.execute(messageFactory.createSelectSectionMessage(chatId, message.from.id))
    }

    private fun sendAnswerForActionWithItem(response: ActionWithTitleResponse, message: Message) {
        val chatId = message.chatId.toString()
        telegramClient.execute(
            messageFactory.createMessageWithItemManagementKeyboard(
                chatId,
                response.answerMessage!!,
            ),
        )
    }
}
