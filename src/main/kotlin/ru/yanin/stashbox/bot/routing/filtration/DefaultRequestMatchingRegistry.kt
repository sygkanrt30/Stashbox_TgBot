package ru.yanin.stashbox.bot.routing.filtration

import org.slf4j.LoggerFactory
import ru.yanin.stashbox.bot.routing.filtration.filters.Filter
import ru.yanin.stashbox.error.FiltersArrayIsEmptyError
import ru.yanin.stashbox.error.PathAlreadyInRegistryError
import kotlin.reflect.KClass

class DefaultRequestMatchingRegistry : RequestMatchingRegistry {
    private val registryExcludedFilters: MutableMap<String, Set<KClass<out Filter>>> = HashMap()

    companion object {
        private val log = LoggerFactory.getLogger(DefaultRequestMatchingRegistry::class.java)
    }

    override fun excludeFiltersFor(
        path: String,
        vararg filterClasses: KClass<out Filter>,
    ): RequestMatchingRegistry {
        if (filterClasses.isEmpty()) {
            throw FiltersArrayIsEmptyError("Excluded filters for $path are empty")
        }

        val normalizedPath = normalize(path)
        if (registryExcludedFilters.containsKey(normalizedPath)) {
            throw PathAlreadyInRegistryError("$path already registered")
        }

        val uniqueFilterClasses = filterClasses.toSet()
        logIfDuplicateExisted(filterClasses.size, uniqueFilterClasses.size)

        registryExcludedFilters[normalizedPath] = uniqueFilterClasses
        return this
    }

    override fun getExcludedFilters(path: String): Set<KClass<out Filter>> =
        registryExcludedFilters[normalize(path)].orEmpty()

    private fun normalize(path: String): String = path.trim().lowercase()

    private fun logIfDuplicateExisted(argLen: Int, transformedListLen: Int) {
        if (log.isDebugEnabled && transformedListLen != argLen) {
            log.debug("Excluded filters are duplicated in the config")
        }
    }
}
