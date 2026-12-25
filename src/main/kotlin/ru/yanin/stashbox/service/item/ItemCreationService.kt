package ru.yanin.stashbox.service.item

import org.telegram.telegrambots.meta.api.objects.Update

interface ItemCreationService {
    fun addItem(userId: Long, update: Update, onTitleRequired: () -> Unit): Boolean

    fun setTitle(userId: Long, title: String): TitleCompletion

    fun skipTitle(userId: Long): TitleCompletion

    fun cancel(userId: Long)
}

enum class TitleCompletion {
    SAVED,
    WAITING_FOR_ALBUM,
    NOT_READY,
}
