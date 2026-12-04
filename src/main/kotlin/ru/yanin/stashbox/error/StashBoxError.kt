package ru.yanin.stashbox.error

/**
 * Fatal configuration error. Application must fail fast.
 * Never catch this — it indicates a deployment/config bug.
 */
open class StashBoxConfigurationError(
    message: String,
    cause: Throwable? = null,
) : Error(message, cause)

class PathAlreadyInRegistryError(
    message: String,
) : StashBoxConfigurationError(message)

class FiltersArrayIsEmptyError(
    message: String? = null,
) : StashBoxConfigurationError(message ?: "Excluded filters array is empty")
