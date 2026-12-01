package ru.yanin.stashbox.bot.handlers.action

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService
import ru.yanin.stashbox.service.user.UserService

@Component
class CreateSectionActionHandler(
    private val stateService: StateService,
    private val userService: UserService,
    private val telegramClient: TelegramClient,
    private val messageFactory: MessageFactory,
) : TelegramUpdateHandler {
    companion object {
        private val log = LoggerFactory.getLogger(CreateSectionActionHandler::class.java)
    }

    override fun canHandle(update: Update): Boolean =
        update.hasMessage() &&
            update.message.hasText() &&
            update.message.text.trim() == Action.CREATE_SECTION.txt

    override fun handle(update: Update): BotApiMethod<*>? {
        log.info("--------Мы в методе")
        val message = update.message
        val chatId = message.chatId.toString()

        val userId = message.from.id
        //todo(2) add filter with check like this
        if (!userService.exists(userId)) {
            log.error("User $userId doesn't exist")
            telegramClient.execute(messageFactory.createDoStartCommandFirstlyMessage(chatId))
            return null
        }
        log.info("--------после if")
        stateService.updateState(userId, State.CREATE_SECTION)
        return messageFactory.createEnterTitleMessage(chatId)
    }
}
