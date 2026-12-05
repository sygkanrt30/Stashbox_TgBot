package ru.yanin.stashbox.excpetion

open class StashBoxException(
    message: String,
    cause: Throwable? = null,
) : Error(message, cause)

class SectionNameMustBeUniqueForUserException(
    message: String,
    cause: Throwable?,
) : StashBoxException(message, cause)
