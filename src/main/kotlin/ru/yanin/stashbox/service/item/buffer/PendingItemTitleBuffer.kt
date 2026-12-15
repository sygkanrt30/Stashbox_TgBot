package ru.yanin.stashbox.service.item.buffer

import ru.yanin.stashbox.domain.item.Item

interface PendingItemTitleBuffer {

    fun add(userId: Long, item: Item)

    fun remove(userId: Long): Item
}