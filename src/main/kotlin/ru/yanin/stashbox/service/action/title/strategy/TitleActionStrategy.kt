package ru.yanin.stashbox.service.action.title.strategy

import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.service.state.State

interface TitleActionStrategy {
    fun supports(state: State): Boolean

    fun handle(text: String, userId: Long): MessageText?
}
