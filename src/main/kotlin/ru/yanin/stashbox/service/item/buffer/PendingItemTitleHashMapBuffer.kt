package ru.yanin.stashbox.service.item.buffer

import org.springframework.stereotype.Component
import ru.yanin.stashbox.domain.item.Item
import java.util.concurrent.ConcurrentHashMap

@Component
class PendingItemTitleHashMapBuffer: PendingItemTitleBuffer {
    private val buffer = ConcurrentHashMap<Long, Item>()

    override fun add(userId: Long, item: Item) {
        check(buffer.putIfAbsent(userId, item) == null) {
            "Item for userId=$userId is already in the buffer"
        }
    }

    override fun remove(userId: Long): Item {
        val item = buffer.remove(userId)
        checkNotNull(item) {
            "Buffer for userId=$userId is empty"
        }
        return item.copyItem()
    }
}
