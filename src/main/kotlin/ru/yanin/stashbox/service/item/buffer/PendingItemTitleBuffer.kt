package ru.yanin.stashbox.service.item.buffer

import ru.yanin.stashbox.domain.item.Item

interface PendingItemTitleBuffer {
    /** Returns true when a new pending item was stored, false when an album item was appended. */
    fun add(userId: Long, item: Item): Boolean

    fun remove(userId: Long): Item
}
