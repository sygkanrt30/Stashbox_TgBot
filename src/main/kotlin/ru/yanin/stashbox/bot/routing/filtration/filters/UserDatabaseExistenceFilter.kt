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
        val user = update.message?.from ?: update.callbackQuery?.from ?: return false
        val userId = user.id
        if (!userService.exists(userId)) {
            log.debug("User $userId doesn't exist")
            val chatId = update.message?.chatId ?: update.callbackQuery?.message?.chatId
            if (chatId == null) {
                return false
            }
            telegramClient.execute(
                messageFactory.createDoStartCommandFirstlyMessage(chatId.toString()),
            )
            return false
        }
        return true
    }

    override fun getFilterName(): String = UserDatabaseExistenceFilter::class.java.simpleName

    override fun getOrder(): Int = Ordered.HIGHEST_PRECEDENCE + 1
}
