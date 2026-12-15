package ru.yanin.stashbox.bot.keyboard.common

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow
import ru.yanin.stashbox.bot.handlers.action.Action

@Component
class CommonKeyboard(
    @Value($$"${request.mapping.confirmation}") private val yes: String,
) {
    fun getCanselReplyKeyboard(): ReplyKeyboardMarkup = ReplyKeyboardMarkup.builder()
        .keyboard(
            listOf(
                KeyboardRow().apply {
                    add(KeyboardButton(Action.CANCEL.txt))
                },
            ),
        ).resizeKeyboard(true)
        .build()

    fun getCanselOrSkipTitleReplyKeyboard(): ReplyKeyboardMarkup = ReplyKeyboardMarkup.builder()
        .keyboard(
            listOf(
                KeyboardRow().apply {
                    add(KeyboardButton(Action.CANCEL.txt))
                    add(KeyboardButton(Action.SKIP_TITLE_FOR_ITEM.txt))
                },
            ),
        ).resizeKeyboard(true)
        .build()

    fun getYesOrCanselReplyKeyboard(): ReplyKeyboardMarkup = ReplyKeyboardMarkup.builder()
        .keyboard(
            listOf(
                KeyboardRow().apply {
                    add(KeyboardButton(Action.CANCEL.txt))
                    add(KeyboardButton(yes))
                },
            ),
        ).resizeKeyboard(true)
        .build()
}
