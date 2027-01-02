package ru.yanin.stashbox.bot.message

enum class MessageText(
    val value: String,
) {
    HI("Hi! I'm Stashbox. Send me the material to save it!"),
    SELECT_SECTION("Select a section"),
    DO_START_FIRST("To start use bot correctly - you have to enter '/start' command"),
    ENTER_SECTION_NAME("Enter section name"),
    ADD_TITLE_FOR_ITEM("You can add title for item for quick search"),
    ENTER_ITEM("Enter something you want to save in the storage"),
    ALL_CONTENT_TYPE_IN_STORAGE("All content types in your storage: "),
    ALL_MEDIA_TYPE_IN_STORAGE("All media types in your storage: "),
    CHOOSE_CONTENT_TYPE("Choose one of content types"),
    CHOOSE_MEDIA_TYPE("Choose one of media types"),
    ITEM_SUCCESSFULLY_SAVED("Item successfully saved into the storage"),
    ENTER_YES_IF_SURE("Press \"✅ Yes, delete all\" to confirm deleting all sections"),
    CANCEL_SUCCESS("The action has been cancelled"),
    FIRSTLY_CHOOSE_SECTION("First, choose the section where you need to save the item"),
    SECTION_CREATED("The section has been created"),
    SECTION_DELETED("The section has been deleted"),
    ALL_SECTIONS_DELETED("All section have been deleted"),
    ITEM_DELETED("Item has deleted successfully"),
    ITEM_DOESNT_DELETED("Item doesn't exist in storage, so there's nothing to delete"),
    CHOSEN_SECTION("Section ** chosen"),
    EXIT("Exit from section"),
    ENTER_TEXT_TO_SEARCH_OR_ANSWER_DOT_ON_ITEM("Enter text to search for the item to delete, or answer '.' on the item"),

    SORRY("Sorry something went wrong"),
    SAME_ITEM("The same item has already in storage"),
    CANCEL("The action has been cancelled"),
    SECTION_WITH_NAME_ALREADY_EXISTS("The section with this name already exists"),
    NO_SECTION_WITH_THIS_NAME("There is no such section"),
}
