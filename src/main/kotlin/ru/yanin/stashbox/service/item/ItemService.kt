package ru.yanin.stashbox.service.item

import org.telegram.telegrambots.meta.api.objects.Update

interface ItemService {
    fun addItemInBuffer(userId: Long, update: Update): Boolean

    fun hasPendingItem(userId: Long): Boolean

    fun setTitle(userId: Long, title: String): String?

    fun setDefaultTitle(userId: Long): String?

    fun saveItemIfTitleAlreadyAdded(userId: Long): Boolean

    fun resetBufferForUser(userId: Long)
}
