package ru.yanin.stashbox.bot.handlers.command

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.user.UserService

@Component
class StartCommandHandler(
    private val telegramClient: TelegramClient,
    private val userService: UserService,
    private val messageFactory: MessageFactory,
) : TelegramUpdateHandler {
    override fun canHandle(update: Update): Boolean =
        update.hasMessage() &&
            update.message.hasText() &&
            update.message.text.substringBefore(' ').trim() == Command.START.cmd

    override fun handle(update: Update): BotApiMethod<*>? {
        val message = update.message

        userService.ensureExists(message.from)

        val chatId = message.chatId.toString()
        telegramClient.execute(messageFactory.createFirstHiMessage(chatId))
        telegramClient.execute(messageFactory.createSelectSectionMessage(chatId, message.from.id))
        return null
    }
}
