package ru.yanin.stashbox.bot.keyboard.current_section

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow
import ru.yanin.stashbox.bot.handlers.action.Action

@Component
class CurrentSectionKeyboard {
    fun getReplyKeyboard(): ReplyKeyboardMarkup = ReplyKeyboardMarkup.builder()
        .keyboard(
            listOf(
                KeyboardRow().apply {
                    add(KeyboardButton(Action.ADD_INFORMATION.txt))
                    add(KeyboardButton(Action.SEARCH_INFORMATION.txt))
                },
                KeyboardRow().apply {
                    add(KeyboardButton(Action.DELETE_INFORMATION.txt))
                    add(KeyboardButton(Action.GET_ALL_INFORMATION.txt))
                },
                KeyboardRow().apply {
                    add(KeyboardButton(Action.EXIT_SECTION.txt))
                },
            ),
        ).resizeKeyboard(true)
        .isPersistent(true)
        .build()
}
