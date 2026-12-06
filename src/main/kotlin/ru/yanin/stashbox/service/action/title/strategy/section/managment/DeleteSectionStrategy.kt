package ru.yanin.stashbox.service.action.title.strategy.section.managment

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.service.action.title.strategy.TitleActionStrategy
import ru.yanin.stashbox.service.section.SectionService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Component
class DeleteSectionStrategy(
    private val sectionService: SectionService,
    private val stateService: StateService,
) : TitleActionStrategy {
    companion object {
        private val log = LoggerFactory.getLogger(DeleteSectionStrategy::class.java)
    }

    override fun supports(state: State): Boolean = state == State.DELETE_SECTION

    override fun handle(title: String, userId: Long): MessageText {
        try {
            val isDeleted = sectionService.deleteSection(userId, title)
            if (isDeleted) {
                return MessageText.SECTION_DELETED
            }
            log.debug("User with id=$userId has no section titled \"$title\"")
            return MessageText.NO_SECTION_WITH_THIS_NAME
        } catch (e: Exception) {
            log.error("Error during section deletion", e)
            return MessageText.SORRY
        } finally {
            stateService.reset(userId)
        }
    }
}
