package ru.yanin.stashbox.service.item.scheduler

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.*
import org.springframework.scheduling.TaskScheduler
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ScheduledFuture

class PendingItemSchedulerImplTest {
    private val taskScheduler = mock(TaskScheduler::class.java)
    private val future = mock(ScheduledFuture::class.java) as ScheduledFuture<*>
    private val scheduler = PendingItemSchedulerImpl(taskScheduler, Duration.ofMillis(700))

    @Test
    fun `rescheduling cancels previous task and ignores its callback`() {
        `when`(taskScheduler.schedule(any(Runnable::class.java), any(Instant::class.java))).thenReturn(future)
        var oldCalls = 0
        var newCalls = 0

        scheduler.schedule(USER_ID, ALBUM_ID) { oldCalls++ }
        scheduler.schedule(USER_ID, ALBUM_ID) { newCalls++ }

        val runnableCaptor = ArgumentCaptor.forClass(Runnable::class.java)
        verify(taskScheduler, times(2)).schedule(runnableCaptor.capture(), any(Instant::class.java))
        verify(future).cancel(false)

        runnableCaptor.allValues[0].run()
        runnableCaptor.allValues[1].run()

        assertThat(oldCalls).isZero()
        assertThat(newCalls).isEqualTo(1)
    }

    @Test
    fun `cancel prevents scheduled callback`() {
        `when`(taskScheduler.schedule(any(Runnable::class.java), any(Instant::class.java))).thenReturn(future)
        var calls = 0
        scheduler.schedule(USER_ID, ALBUM_ID) { calls++ }

        val runnableCaptor = ArgumentCaptor.forClass(Runnable::class.java)
        verify(taskScheduler).schedule(runnableCaptor.capture(), any(Instant::class.java))
        scheduler.cancel(USER_ID, ALBUM_ID)
        runnableCaptor.value.run()

        verify(future).cancel(false)
        assertThat(calls).isZero()
    }

    @Test
    fun `rejects nonpositive quiet period`() {
        org.assertj.core.api.Assertions.assertThatThrownBy {
            PendingItemSchedulerImpl(taskScheduler, Duration.ZERO)
        }.isInstanceOf(IllegalArgumentException::class.java)
    }

    private companion object {
        const val USER_ID = 17L
        const val ALBUM_ID = "album-17"
    }
}
