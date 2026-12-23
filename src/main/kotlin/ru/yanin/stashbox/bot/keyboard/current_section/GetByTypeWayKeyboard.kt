package ru.yanin.stashbox.bot.keyboard.current_section

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow
import org.springframework.stereotype.Component
import ru.yanin.stashbox.bot.handlers.action.Action

@Component
class GetByTypeWayKeyboard {
    fun getReplyKeyboard(): ReplyKeyboardMarkup = ReplyKeyboardMarkup.builder()
        .keyboard(
            listOf(
                KeyboardRow().apply {
                    add(KeyboardButton(Action.CONTENT_TYPE.txt))
                    add(KeyboardButton(Action.MEDIA_TYPE.txt))
                },
            ),
        )
        .resizeKeyboard(true)
        .build()
}
