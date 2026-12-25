package ru.yanin.stashbox.service.action.title.strategy.item

import org.springframework.stereotype.Component
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.service.action.title.strategy.TitleActionStrategy
import ru.yanin.stashbox.service.item.ItemCreationService
import ru.yanin.stashbox.service.item.TitleCompletion
import ru.yanin.stashbox.service.state.State

@Component
class AddItemTitleStrategy(
    private val itemService: ItemCreationService,
) : TitleActionStrategy {
    override fun supports(state: State): Boolean = state == State.ADD_ITEM

    override fun handle(text: String, userId: Long): MessageText? {
        check(itemService.setTitle(userId, text) != TitleCompletion.NOT_READY) {
            "Could not save pending item for userId=$userId after setting its title"
        }
        return MessageText.ITEM_SUCCESSFULLY_SAVED
    }
}
