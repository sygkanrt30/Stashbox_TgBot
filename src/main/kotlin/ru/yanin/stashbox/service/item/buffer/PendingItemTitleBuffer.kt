package ru.yanin.stashbox.service.item.buffer

import ru.yanin.stashbox.domain.item.Item

interface PendingItemTitleBuffer {
    /** Returns true when a new pending item was stored, false when an album item was appended. */
    fun add(userId: Long, item: Item): Boolean

    fun hasPendingItem(userId: Long): Boolean

    fun setTitle(userId: Long, title: String): String?

    fun setDefaultTitle(userId: Long): String?

    fun takeIfTitleSet(userId: Long): Item?

    fun resetForUser(userId: Long)
}
