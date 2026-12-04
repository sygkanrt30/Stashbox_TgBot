package ru.yanin.stashbox.bot.routing.filtration

import ru.yanin.stashbox.bot.routing.filtration.filters.Filter

class DefaultFilterChain(
    private val filters: List<Filter>,
    private val registry: RequestMatchingRegistry,
) : FilterChain {
    override fun getFilters(): List<Filter> = filters

    override fun getFiltersFor(path: String?): List<Filter> =
        if (path == null) {
            filters
        } else {
            filters.filterNot { registry.isExcluded(path, it::class) }
        }
}
