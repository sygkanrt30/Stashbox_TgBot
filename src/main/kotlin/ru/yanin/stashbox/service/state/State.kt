package ru.yanin.stashbox.service.state

enum class State(
    val isSectionManagement: Boolean,
) {
    IDLE(false),
    CREATE_SECTION(true),
    DELETE_SECTION(true),
    DELETE_ALL_SECTIONS(true),

    ADD_INFORMATION(false),
}
