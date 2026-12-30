package ru.yanin.stashbox.bot.keyboard.current_section

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow
import ru.yanin.stashbox.bot.config.telegram.TelegramCallbackPrefixes
import ru.yanin.stashbox.service.item.attachment.ItemAttachmentTypesService
import ru.yanin.stashbox.service.item.type.ItemTypesService

@Component
class GetByTypeWayKeyboard(
    private val itemTypesService: ItemTypesService,
    private val itemAttachmentTypesService: ItemAttachmentTypesService,
    private val prefixes: TelegramCallbackPrefixes,
) {
    fun getInlineContentTypeKeyboard(userId: Long): InlineKeyboardMarkup {
        val buttons = itemTypesService.getAllContentTypesExists(userId).map { value ->
            InlineKeyboardRow().apply {
                add(
                    InlineKeyboardButton.builder()
                        .text(value.name.lowercase().replaceFirstChar { it.titlecase() })
                        .callbackData("${prefixes.contentTypePrefix}$value")
                        .build(),
                )
            }
        }.toList()

        return InlineKeyboardMarkup.builder()
            .keyboard(buttons)
            .build()
    }

    fun getInlineMediaTypeKeyboard(userId: Long): InlineKeyboardMarkup {
        val buttons = itemAttachmentTypesService.getAllMediaTypesExists(userId).map { value ->
            InlineKeyboardRow().apply {
                add(
                    InlineKeyboardButton.builder()
                        .text(value.name.lowercase().replaceFirstChar { it.titlecase() })
                        .callbackData("${prefixes.mediaTypePrefix}$value")
                        .build(),
                )
            }
        }.toList()

        return InlineKeyboardMarkup.builder()
            .keyboard(buttons)
            .build()
    }
}
