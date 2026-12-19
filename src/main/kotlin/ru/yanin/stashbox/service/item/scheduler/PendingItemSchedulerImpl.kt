package ru.yanin.stashbox.service.item.scheduler

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.TaskScheduler
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ScheduledFuture

@Service
class PendingItemSchedulerImpl(
    @Qualifier("albumPromptScheduler") private val scheduler: TaskScheduler,
    @Value($$"${item.pending.quiet-period:700ms}") private val quietPeriod: Duration,
) : PendingItemScheduler {
    private data class TimerKey(
        val userId: Long,
        val mediaGroupId: String,
    )

    private class ScheduledAction {
        @Volatile
        var future: ScheduledFuture<*>? = null
    }

    private val scheduledActions = ConcurrentHashMap<TimerKey, ScheduledAction>()

    init {
        require(!quietPeriod.isNegative && !quietPeriod.isZero) {
            "Quiet period must be positive"
        }
    }

    override fun schedule(userId: Long, mediaGroupId: String, onQuiet: () -> Unit) {
        val key = TimerKey(userId, mediaGroupId)

        scheduledActions.compute(key) { _, previous ->
            previous?.future?.cancel(false)

            val action = ScheduledAction()
            val future = scheduler.schedule(
                {
                    if (scheduledActions.remove(key, action)) {
                        onQuiet()
                    }
                },
                Instant.now().plus(quietPeriod),
            )
            action.future = future
            action
        }
    }

    override fun cancel(userId: Long, mediaGroupId: String) {
        val key = TimerKey(userId, mediaGroupId)
        scheduledActions.remove(key)?.future?.cancel(false)
    }
}
