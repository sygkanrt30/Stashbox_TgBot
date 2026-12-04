package ru.yanin.stashbox.bot.routing.filtration.filters

import org.slf4j.LoggerFactory
import org.springframework.core.Ordered
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.user.UserService

@Component
class UserDatabaseExistenceFilter(
    private val userService: UserService,
    private val messageFactory: MessageFactory,
    private val telegramClient: TelegramClient,
) : Filter,
    Ordered {
    companion object {
        private val log = LoggerFactory.getLogger(UserDatabaseExistenceFilter::class.java)
    }

    override fun filter(update: Update): Boolean {
        val userId = update.message.from.id
        if (!userService.exists(userId)) {
            log.debug("User $userId doesn't exist")
            telegramClient.execute(
                messageFactory.createDoStartCommandFirstlyMessage(update.message.chatId.toString()),
            )
            return false
        }
        return true
    }

    override fun getFilterName(): String = UserDatabaseExistenceFilter::class.java.simpleName

    override fun getOrder(): Int = Ordered.HIGHEST_PRECEDENCE + 1
}
