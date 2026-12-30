package ru.yanin.stashbox.bot.config.telegram

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "telegram.media")
data class TelegramMediaLimits(
    val captionLimit: Int,
    val groupLimit: Int,
    val messageLimit: Int,
) {
    init {
        require(captionLimit > 0) { "Caption limit must be positive" }
        require(groupLimit >= 2) { "Group limit must be at least 2" }
        require(messageLimit >= 2) { "Message limit must be at least 2" }
    }
}
