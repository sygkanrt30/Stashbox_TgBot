package ru.yanin.stashbox.bot.routing.filtration

import ru.yanin.stashbox.bot.routing.filtration.filters.Filter

interface FilterChain {
    fun getFilters(): List<Filter>

    fun getFiltersFor(path: String?): List<Filter>
}
