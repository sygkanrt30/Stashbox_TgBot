package ru.yanin.stashbox.bot.handlers.action

enum class Action(
    val txt: String,
) {
    // section
    CREATE_SECTION("➕ Create section"),
    DELETE_ALL_SECTIONS("🧹 Delete all sections"),
    DELETE_SECTION("🗑 Delete section"),

    // current section
    ADD_INFORMATION("➕ Add item"),
    SEARCH_INFORMATION("🔎 Search items"),
    DELETE_INFORMATION("🗑 Delete item"),
    GET_ALL_INFORMATION("📚 Get all by type"),
    EXIT_SECTION("↩️ Exit section"),

    // item
    SKIP_TITLE_FOR_ITEM("Skip title"),

    // common
    CANCEL("❌ Cancel"),
}
