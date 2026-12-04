package ru.yanin.stashbox.bot.message

enum class MessageText(
    val value: String,
) {
    HI("Hi! I'm Stashbox. Send me the material to save it!"),
    SELECT_SECTION("Select a section"),
    DO_START_FIRST("To start use bot correctly - you have to enter '/start' command"),
    ENTER_SECTION_NAME("Enter section name"),
    CANCEL_SUCCESS("The action has been cancelled"),
}
