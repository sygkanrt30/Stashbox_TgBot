package ru.yanin.stashbox.bot.handlers.action

enum class Action(
    val txt: String,
) {
    // section
    CREATE_SECTION("➕ Create section"),
    DELETE_ALL_SECTIONS("🧹 Delete all sections"),
    DELETE_SECTION("🗑 Delete section"),

    // current section
    ADD_ITEM("➕ Add item"),
    SEARCH_ITEMS("🔎 Search items"),
    DELETE_ITEM("🗑 Delete item"),
    GET_ITEMS_BY_TYPE("📚 Get items by type"),
    EXIT_SECTION("↩️ Exit section"),

    // item
    SKIP_TITLE_FOR_ITEM("Skip title"),
    CONTENT_TYPE("Content type"),
    MEDIA_TYPE("Media type"),

    // common
    CANCEL("❌ Cancel"),
}
