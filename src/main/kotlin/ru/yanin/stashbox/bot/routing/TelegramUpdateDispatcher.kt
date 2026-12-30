package ru.yanin.stashbox.bot.routing

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.bot.routing.filtration.FilterChain

@Component
class TelegramUpdateDispatcher(
    private val router: TelegramUpdateRouter,
    private val filterChain: FilterChain,
) {
    companion object {
        private val log = LoggerFactory.getLogger(TelegramUpdateDispatcher::class.java)
    }

    fun dispatch(update: Update): BotApiMethod<*>? {
        val chatId = update.message?.chatId ?: update.callbackQuery?.message?.chatId
        log.info("Received update with chatId: {}", chatId?.toString() ?: "unknown")

        for (filter in filterChain.getFiltersFor(resolvePath(update))) {
            if (!filter.filter(update)) {
                log.debug(
                    "The filter {} didn't allow update with message id {} through",
                    filter.javaClass.simpleName,
                    update.message?.messageId ?: update.callbackQuery?.message?.messageId,
                )
                return null
            }
            log.debug("Message passed filter {}", filter.javaClass.simpleName)
        }
        return router.handle(update)
    }

    private fun resolvePath(update: Update): String? {
        val text = update.message?.text?.trim().orEmpty()
        if (text.isEmpty()) {
            return null
        }
        return if (text.startsWith('/')) {
            text.substringBefore(' ').substringBefore('@')
        } else {
            text
        }
    }
}
