package ru.yanin.stashbox.service.state

enum class State(
    val isSectionManagement: Boolean,
    val isItemManagement: Boolean,
) {
    IDLE(false, false),
    CREATE_SECTION(true, false),
    DELETE_SECTION(true, false),
    DELETE_ALL_SECTIONS(true, false),

    ADD_ITEM(false, true),
    GET_ITEMS_BY_TYPE(false, true),
    DELETE_ITEM(false, true),
}
