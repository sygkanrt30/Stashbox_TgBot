package ru.yanin.stashbox.service.item.buffer

import ru.yanin.stashbox.domain.item.Item
import java.util.concurrent.ConcurrentHashMap

class PendingItemTitleBuffer {
    private val buffer = ConcurrentHashMap<Long, Item>()

    fun add(userId: Long, item: Item) {
        check(buffer.putIfAbsent(userId, item) == null) {
            "Item for userId=$userId is already in the buffer"
        }
    }

    fun remove(userId: Long): Item {
        val item = buffer.remove(userId)
        checkNotNull(item) {
            "Buffer for userId=$userId is empty"
        }
        return item.copyItem()
    }
}
