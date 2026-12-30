package ru.yanin.stashbox.bot.handlers.action.section

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient
import ru.yanin.stashbox.bot.config.telegram.TelegramCallbackPrefixes
import ru.yanin.stashbox.bot.handlers.TelegramUpdateHandler
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.bot.message.utils.MessageFactory
import ru.yanin.stashbox.service.section.CurrentSectionService
import java.util.UUID

@Component
class ChooseSectionActionHandler(
    private val messageFactory: MessageFactory,
    private val telegramClient: TelegramClient,
    private val currentSectionService: CurrentSectionService,
    private val prefixes: TelegramCallbackPrefixes,
) : TelegramUpdateHandler {
    override fun canHandle(update: Update): Boolean {
        if (update.hasCallbackQuery()) {
            val data = update.callbackQuery.data
            return data != null && data.startsWith(prefixes.sectionPrefix)
        }
        return false
    }

    override fun handle(update: Update): BotApiMethod<*>? {
        val callbackQuery = update.callbackQuery
        val userId = callbackQuery.from.id
        val sectionId = UUID.fromString(callbackQuery.data.substring(prefixes.sectionPrefix.length))

        val chatId = callbackQuery.message?.chatId?.toString()
            ?: return AnswerCallbackQuery(callbackQuery.id)
        val currentSectionName = try {
            currentSectionService.setCurrentSection(userId, sectionId)
        } catch (_: Exception) {
            telegramClient.execute(
                messageFactory.createMessageWithSectionManagementKeyboard(chatId, MessageText.SORRY),
            )
            return AnswerCallbackQuery(callbackQuery.id)
        }

        telegramClient.execute(
            messageFactory.createChosenSectionMessage(
                chatId,
                currentSectionName,
            ),
        )
        return AnswerCallbackQuery(callbackQuery.id)
    }
}
