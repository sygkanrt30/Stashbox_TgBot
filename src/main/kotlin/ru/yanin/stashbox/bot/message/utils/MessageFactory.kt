package ru.yanin.stashbox.bot.message.utils

import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto
import org.telegram.telegrambots.meta.api.objects.InputFile
import ru.yanin.stashbox.bot.keyboard.common.CommonKeyboard
import ru.yanin.stashbox.bot.keyboard.current_section.CurrentSectionKeyboard
import ru.yanin.stashbox.bot.keyboard.current_section.GetByTypeWayKeyboard
import ru.yanin.stashbox.bot.keyboard.section_managment.SectionManagementKeyboard
import ru.yanin.stashbox.bot.message.MessageText

@Component
class MessageFactory(
    private val sectionManagementKeyboard: SectionManagementKeyboard,
    private val currentSectionKeyboard: CurrentSectionKeyboard,
    private val commonKeyboard: CommonKeyboard,
    private val getByTypeWayKeyboard: GetByTypeWayKeyboard,
) {
    fun createFirstHiMessage(chatId: String): BotApiMethod<*> = getSampleOfMessage(chatId)
        .text(MessageText.HI.value)
        .replyMarkup(sectionManagementKeyboard.getReplyKeyboard())
        .build()

    fun createCancelSuccessMessageInSectionManagementLevel(chatId: String): BotApiMethod<*> =
        getSampleOfMessage(chatId)
            .text(MessageText.CANCEL_SUCCESS.value)
            .replyMarkup(sectionManagementKeyboard.getReplyKeyboard())
            .build()

    fun createCancelSuccessMessageInItemManagementLevel(chatId: String): BotApiMethod<*> =
        getSampleOfMessage(chatId)
            .text(MessageText.CANCEL_SUCCESS.value)
            .replyMarkup(currentSectionKeyboard.getReplyKeyboard())
            .build()

    fun createMustChooseSectionInItemManagementLevel(chatId: String): BotApiMethod<*> =
        getSampleOfMessage(chatId)
            .text(MessageText.FIRSTLY_CHOOSE_SECTION.value)
            .replyMarkup(currentSectionKeyboard.getReplyKeyboard())
            .build()

    fun createEnterTitleItemManagementLevel(chatId: String): BotApiMethod<*> =
        getSampleOfMessage(chatId)
            .text(MessageText.ADD_TITLE_FOR_ITEM.value)
            .replyMarkup(commonKeyboard.getCanselOrSkipTitleReplyKeyboard())
            .build()

    fun createSelectSectionMessage(chatId: String, userId: Long): BotApiMethod<*> = getSampleOfMessage(chatId)
        .text(MessageText.SELECT_SECTION.value)
        .replyMarkup(sectionManagementKeyboard.getInlineKeyboard(userId))
        .build()

    fun createDoStartCommandFirstlyMessage(chatId: String): BotApiMethod<*> = getSampleOfMessage(chatId)
        .text(MessageText.DO_START_FIRST.value)
        .build()

    fun createMessageWithSectionManagementKeyboard(chatId: String, text: MessageText): BotApiMethod<*> =
        getSampleOfMessage(chatId)
            .text(text.value)
            .replyMarkup(sectionManagementKeyboard.getReplyKeyboard())
            .build()

    fun createMessageWithItemManagementKeyboard(chatId: String, text: MessageText): BotApiMethod<*> =
        createMessageWithItemManagementKeyboard(chatId, text.value)

    fun createMessageWithItemManagementKeyboard(chatId: String, text: String): BotApiMethod<*> =
        getSampleOfMessage(chatId)
            .text(text)
            .replyMarkup(currentSectionKeyboard.getReplyKeyboard())
            .build()

    fun createMessageWithCanselReplyKeyboard(chatId: String, text: String): BotApiMethod<*> = getSampleOfMessage(chatId)
        .text(text)
        .replyMarkup(commonKeyboard.getCanselReplyKeyboard())
        .build()

    fun createChooseContentTypeMessage(chatId: String, userId: Long): BotApiMethod<*> = getSampleOfMessage(chatId)
        .text(MessageText.ALL_CONTENT_TYPE_IN_STORAGE.value)
        .replyMarkup(getByTypeWayKeyboard.getInlineContentTypeKeyboard(userId))
        .build()

    fun createChooseMediaTypeMessage(chatId: String, userId: Long): BotApiMethod<*> = getSampleOfMessage(chatId)
        .text(MessageText.ALL_MEDIA_TYPE_IN_STORAGE.value)
        .replyMarkup(getByTypeWayKeyboard.getInlineMediaTypeKeyboard(userId))
        .build()

    fun createYesOrCanselMessage(chatId: String): BotApiMethod<*> = getSampleOfMessage(chatId)
        .text(MessageText.ENTER_YES_IF_SURE.value)
        .replyMarkup(commonKeyboard.getYesOrCanselReplyKeyboard())
        .build()

    fun createChosenSectionMessage(chatId: String, sectionName: String): BotApiMethod<*> = getSampleOfMessage(chatId)
        .text(MessageText.CHOSEN_SECTION.value.replace("**", sectionName))
        .replyMarkup(currentSectionKeyboard.getReplyKeyboard())
        .build()

    fun createTextItemMessage(chatId: String, text: String): BotApiMethod<*> = getSampleOfMessage(chatId)
        .text(text)
        .build()

    fun createArticleMessage(chatId: String, text: String, telegramFileId: String): SendPhoto = SendPhoto.builder()
        .chatId(chatId)
        .photo(InputFile(telegramFileId))
        .apply { if (text.isNotEmpty()) caption(text) }
        .build()

    private fun getSampleOfMessage(chatId: String): SendMessage.SendMessageBuilder<*, *> = SendMessage.builder()
        .chatId(chatId)
}
