package ru.yanin.stashbox.bot.routing.filtration

import ru.yanin.stashbox.bot.routing.filtration.filters.Filter
import kotlin.reflect.KClass

interface RequestMatchingRegistry {
    fun excludeFiltersFor(
        path: String,
        vararg filterClasses: KClass<out Filter>,
    ): RequestMatchingRegistry

    fun getExcludedFilters(path: String): Set<KClass<out Filter>>

    fun isExcluded(
        path: String,
        filterClass: KClass<out Filter>,
    ): Boolean = filterClass in getExcludedFilters(path)
}
