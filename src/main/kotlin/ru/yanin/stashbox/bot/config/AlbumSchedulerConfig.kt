package ru.yanin.stashbox.bot.config

import org.springframework.boot.task.ThreadPoolTaskSchedulerBuilder
import org.springframework.boot.task.ThreadPoolTaskSchedulerCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AlbumSchedulerConfig {
    @Bean
    fun removeCancelledTasksFromQueueCustomizer() = ThreadPoolTaskSchedulerCustomizer { scheduler ->
        scheduler.setRemoveOnCancelPolicy(true)
    }

    @Bean("albumPromptScheduler")
    fun albumPromptScheduler(builder: ThreadPoolTaskSchedulerBuilder) = builder.build()
}
