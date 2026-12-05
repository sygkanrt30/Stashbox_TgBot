package ru.yanin.stashbox.service.action.title.strategy.section.managment

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.excpetion.SectionNameMustBeUniqueForUserException
import ru.yanin.stashbox.service.action.title.strategy.TitleActionStrategy
import ru.yanin.stashbox.service.section.SectionService
import ru.yanin.stashbox.service.state.State
import ru.yanin.stashbox.service.state.StateService

@Component
class AddSectionStrategy(
    private val sectionService: SectionService,
    private val stateService: StateService,
) : TitleActionStrategy {
    companion object {
        private val log = LoggerFactory.getLogger(AddSectionStrategy::class.java)
    }

    override fun supports(state: State): Boolean = state == State.CREATE_SECTION

    override fun handle(title: String, userId: Long): MessageText {
        try {
            sectionService.createSection(userId, title)
            return MessageText.SECTION_CREATED
        } catch (e: SectionNameMustBeUniqueForUserException) {
            log.error("Section with name '{}' already exists for user {}", title, userId, e)
            return MessageText.SECTION_WITH_NAME_ALREADY_EXISTS
        } catch (e: Exception) {
            log.error("Error during section creation", e)
            return MessageText.SORRY
        } finally {
            stateService.reset(userId)
        }
    }
}
