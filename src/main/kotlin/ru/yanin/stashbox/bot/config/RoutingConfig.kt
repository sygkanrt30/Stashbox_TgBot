package ru.yanin.stashbox.bot.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.yanin.stashbox.bot.handlers.command.Command
import ru.yanin.stashbox.bot.routing.filtration.DefaultFilterChain
import ru.yanin.stashbox.bot.routing.filtration.DefaultRequestMatchingRegistry
import ru.yanin.stashbox.bot.routing.filtration.FilterChain
import ru.yanin.stashbox.bot.routing.filtration.filters.Filter
import ru.yanin.stashbox.bot.routing.filtration.filters.UserDatabaseExistenceFilter

@Configuration
class RoutingConfig {
    @Bean
    fun filterChain(filters: List<Filter>): FilterChain =
        DefaultFilterChain(
            filters = filters,
            registry =
                DefaultRequestMatchingRegistry()
                    .excludeFiltersFor(Command.START.cmd, UserDatabaseExistenceFilter::class),
        )
}
