package ru.yanin.stashbox.bot.handlers.action

enum class Action(
    val txt: String,
) {
    // section
    CREATE_SECTION("Create section"),
    DELETE_ALL_SECTIONS("Clear storage"),
    DELETE_SECTION("Delete section"),

    // common
    CANCEL("Cancellation of the action"),
}
