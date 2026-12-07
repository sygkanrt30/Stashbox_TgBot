package ru.yanin.stashbox.service.action.title.strategy.section.managment

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.service.action.title.strategy.TitleActionStrategy
import ru.yanin.stashbox.service.section.SectionService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Component
class DeleteAllSectionStrategy(
    private val sectionService: SectionService,
    private val stateService: StateService,
    @Value($$"${request.mapping.confirmation}") private val yes: String,
) : TitleActionStrategy {
    companion object {
        private val log = LoggerFactory.getLogger(DeleteAllSectionStrategy::class.java)
    }

    override fun supports(state: State): Boolean = state == State.DELETE_ALL_SECTIONS

    override fun handle(text: String, userId: Long): MessageText {
        try {
            if (text.trim().lowercase() != yes) {
                return MessageText.CANCEL
            }
            sectionService.deleteAllSections(userId)
            return MessageText.ALL_SECTIONS_DELETED
        } catch (e: Exception) {
            log.error("Error during section deletion", e)
            return MessageText.SORRY
        } finally {
            stateService.reset(userId)
        }
    }
}
