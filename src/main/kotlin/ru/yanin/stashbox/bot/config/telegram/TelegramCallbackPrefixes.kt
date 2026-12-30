package ru.yanin.stashbox.bot.config.telegram

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "telegram.callbacks")
data class TelegramCallbackPrefixes(
    val contentTypePrefix: String,
    val mediaTypePrefix: String,
    val sectionPrefix: String,
)
