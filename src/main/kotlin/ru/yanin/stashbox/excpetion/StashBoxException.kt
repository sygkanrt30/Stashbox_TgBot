package ru.yanin.stashbox.excpetion

import org.postgresql.util.PSQLException

open class StashBoxException(
    message: String,
    cause: Throwable? = null,
) : Error(message, cause)

class SectionNameMustBeUniqueForUserException(
    message: String,
    cause: Throwable?,
) : StashBoxException(message, cause)

fun isTelegramFileUniqueConstraintException(cause: PSQLException?): Boolean = cause?.sqlState == "23505" &&
    cause.serverErrorMessage?.constraint == "unique_telegram_file_unique_id"
