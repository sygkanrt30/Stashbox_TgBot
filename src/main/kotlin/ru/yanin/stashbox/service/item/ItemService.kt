package ru.yanin.stashbox.service.item

import org.telegram.telegrambots.meta.api.objects.Update

interface ItemService {
    fun addItemInBuffer(userId: Long, update: Update): Boolean
}
