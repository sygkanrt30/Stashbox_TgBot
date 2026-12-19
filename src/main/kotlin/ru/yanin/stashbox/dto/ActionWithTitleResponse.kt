package ru.yanin.stashbox.dto

import ru.yanin.stashbox.bot.message.MessageText

data class ActionWithTitleResponse(
    val answerMessage: MessageText?,
    val isActionWithSection: Boolean,
    val isActionWithItem: Boolean,
)
