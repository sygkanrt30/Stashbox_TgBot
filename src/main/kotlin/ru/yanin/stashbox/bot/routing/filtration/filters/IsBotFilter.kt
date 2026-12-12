package ru.yanin.stashbox.bot.routing.filtration.filters

import org.slf4j.LoggerFactory
import org.springframework.core.Ordered
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.Update

@Component
class IsBotFilter :
    Filter,
    Ordered {
    companion object {
        private val log = LoggerFactory.getLogger(IsBotFilter::class.java)
    }

    override fun filter(update: Update): Boolean {
        val user = update.message?.from ?: update.callbackQuery?.from ?: return false
        if (user.isBot) {
            log.debug("Ignoring bot {}/{}", user.id, user.userName)
            return false
        }
        return true
    }

    override fun getFilterName(): String = IsBotFilter::class.java.simpleName

    override fun getOrder(): Int = Ordered.HIGHEST_PRECEDENCE
}
