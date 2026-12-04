package ru.yanin.stashbox.bot.routing.filtration

import org.slf4j.LoggerFactory
import ru.yanin.stashbox.bot.routing.filtration.filters.Filter
import ru.yanin.stashbox.error.FiltersArrayIsEmptyError
import ru.yanin.stashbox.error.PathAlreadyInRegistryError

class DefaultRequestMatchingRegistry : RequestMatchingRegistry {
    private val registryExcludedFilters: MutableMap<String, List<String>> = HashMap()

    companion object {
        private val log = LoggerFactory.getLogger(DefaultRequestMatchingRegistry::class.java)
    }

    override fun excludeFiltersFor(path: String, vararg filters: Filter): DefaultRequestMatchingRegistry {
        val isPathAlreadyInRegistry = registryExcludedFilters.keys
            .any { key -> key.equals(path, ignoreCase = true) }

        if (isPathAlreadyInRegistry) {
            throw PathAlreadyInRegistryError("$path already registered")
        }

        if (filters.isEmpty()) {
            throw FiltersArrayIsEmptyError()
        }

        val uniqueFilerNames: MutableList<String> =
            filters.map { it.getFilterName() }
                .distinct()
                .toMutableList()

        logIfDuplicateExisted(filters.size, uniqueFilerNames.size)

        registryExcludedFilters[path] = uniqueFilerNames
        return this
    }

    override fun getFilterNames(path: String): List<String> = registryExcludedFilters[path].orEmpty()

    private fun logIfDuplicateExisted(argLen: Int, transformedListLen: Int) {
        if (log.isDebugEnabled && transformedListLen != argLen) {
            log.debug("Excluded filters are duplicated in the config")
        }
    }
}
