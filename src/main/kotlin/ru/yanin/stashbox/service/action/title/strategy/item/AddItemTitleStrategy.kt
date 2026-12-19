package ru.yanin.stashbox.service.action.title.strategy.item

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.service.action.title.strategy.TitleActionStrategy
import ru.yanin.stashbox.service.item.ItemService
import ru.yanin.stashbox.service.item.scheduler.PendingItemScheduler
import ru.yanin.stashbox.service.state.State

@Component
class AddItemTitleStrategy(
    private val itemService: ItemService,
    private val pendingItemScheduler: PendingItemScheduler,
) : TitleActionStrategy {
    companion object {
        private val log = LoggerFactory.getLogger(AddItemTitleStrategy::class.java)
    }

    override fun supports(state: State): Boolean = state == State.ADD_INFORMATION

    override fun handle(text: String, userId: Long): MessageText? {
        val mediaGroupId = itemService.setTitle(userId, text)
        if (mediaGroupId == null) {
            check(itemService.saveItemIfTitleAlreadyAdded(userId)) {
                "Could not save pending item for userId=$userId after setting its title"
            }
            return MessageText.ITEM_SUCCESSFULLY_SAVED
        }

        pendingItemScheduler.schedule(userId, mediaGroupId) {
            if (!itemService.saveItemIfTitleAlreadyAdded(userId)) {
                log.debug("Pending album for userId={} has no title when the quiet timer expired", userId)
            }
        }
        return MessageText.ITEM_SUCCESSFULLY_SAVED
    }
}
