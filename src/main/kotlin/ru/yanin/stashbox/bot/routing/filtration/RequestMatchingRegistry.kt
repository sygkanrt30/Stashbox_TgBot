package ru.yanin.stashbox.bot.routing.filtration

import ru.yanin.stashbox.bot.routing.filtration.filters.Filter

interface RequestMatchingRegistry {
    fun excludeFiltersFor(path: String, vararg filters: Filter): DefaultRequestMatchingRegistry

    fun getFilterNames(path: String): List<String>
}
