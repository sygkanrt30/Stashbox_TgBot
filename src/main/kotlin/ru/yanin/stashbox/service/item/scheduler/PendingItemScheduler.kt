package ru.yanin.stashbox.service.item.scheduler

interface PendingItemScheduler {
    fun schedule(userId: Long, mediaGroupId: String, onQuiet: () -> Unit)

    fun cancel(userId: Long, mediaGroupId: String)
}
