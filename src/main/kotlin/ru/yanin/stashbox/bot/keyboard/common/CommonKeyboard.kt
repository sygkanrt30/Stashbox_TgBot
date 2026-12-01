package ru.yanin.stashbox.bot.keyboard.common

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow
import ru.yanin.stashbox.bot.handlers.action.Action

@Component
class CommonKeyboard {

    fun getCanselReplyKeyboard(): ReplyKeyboardMarkup = ReplyKeyboardMarkup.builder()
        .keyboard(
            listOf(
                KeyboardRow().apply {
                    add(KeyboardButton(Action.CANCEL.txt))
                },
            ),
        ).resizeKeyboard(true)
        .build()
}