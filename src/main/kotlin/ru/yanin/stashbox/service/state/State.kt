package ru.yanin.stashbox.service.state

enum class State(
    val isSectionManagement: Boolean,
    val isItemManagement: Boolean,
) {
    IDLE(false, false),
    CREATE_SECTION(true, false),
    DELETE_SECTION(true, false),
    DELETE_ALL_SECTIONS(true, false),

    ADD_INFORMATION(false, true),
}
