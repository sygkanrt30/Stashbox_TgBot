package ru.yanin.stashbox.bot.keyboard.current_section

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow
import ru.yanin.stashbox.service.item.type.ItemContentTypeService

@Component
class GetByTypeWayKeyboard(
    private val itemContentTypeService: ItemContentTypeService,
) {
    fun getInlineKeyboard(userId: Long): InlineKeyboardMarkup {
        val buttons = itemContentTypeService.getAllContentTypeExists(userId).map { value ->
            InlineKeyboardRow().apply {
                add(
                    InlineKeyboardButton.builder()
                        .text(value.name.lowercase().replaceFirstChar { it.titlecase() })
                        .callbackData("contentType:$value")
                        .build(),
                )
            }
        }.toList()

        return InlineKeyboardMarkup.builder()
            .keyboard(buttons)
            .build()
    }
}
