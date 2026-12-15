package ru.yanin.stashbox.bot.handlers.action

enum class Action(
    val txt: String,
) {
    // section
    CREATE_SECTION("➕ Create section"),
    DELETE_ALL_SECTIONS("🧹 Delete all sections"),
    DELETE_SECTION("🗑 Delete section"),

    // current section
    ADD_INFORMATION("➕ Add information"),
    SEARCH_INFORMATION("🔎 Search by name"),
    DELETE_INFORMATION("🗑 Delete information"),
    GET_ALL_INFORMATION("📚 Get all information"),
    EXIT_SECTION("↩️ Exit section"),

    // item
    SKIP_TITLE_FOR_ITEM("Skip title"),

    // common
    CANCEL("❌ Cancel"),
}
