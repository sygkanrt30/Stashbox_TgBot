package ru.yanin.stashbox.bot.handlers

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.handlers.action.Action
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.action.title.TitleActionService

@Component
class TitleHandler(
    @Value($$"${validation.title.lenght.max}") private val titleMaxLength: Int,
    private val titleActionService: TitleActionService,
    private val telegramClient: TelegramClient,
    private val messageFactory: MessageFactory,
) : TelegramUpdateHandler {
    override fun canHandle(update: Update): Boolean {
        if (update.hasMessage() && update.message.hasText()) {
            val text = update.message.text.trim()
            if (text.length <= titleMaxLength && text !in unhandledSectionActions) {
                return true
            }
        }
        return false
    }

    override fun handle(update: Update): BotApiMethod<*>? {
        val message = update.message

        val response = titleActionService.handleTitle(message.text.trim(), message.from.id)

        if (response.isActionWithSection && response.answerMessage != null) {
            val chatId = message.chatId.toString()
            telegramClient.execute(
                messageFactory.createMessageWithSectionManagementKeyboard(
                    chatId,
                    response.answerMessage,
                ),
            )
            telegramClient.execute(messageFactory.createSelectSectionMessage(chatId, message.from.id))
        }
        // todo №2 answer if do search by title
        return null
    }

    private companion object {
        val unhandledSectionActions = setOf(
            Action.ADD_INFORMATION.txt,
            Action.SEARCH_INFORMATION.txt,
            Action.DELETE_INFORMATION.txt,
            Action.GET_ALL_INFORMATION.txt,
            Action.EXIT_SECTION.txt,
        )
    }
}
