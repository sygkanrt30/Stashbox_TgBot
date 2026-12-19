package ru.yanin.stashbox.service.action.title

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import ru.yanin.stashbox.bot.message.MessageText
import ru.yanin.stashbox.dto.ActionWithTitleResponse
import ru.yanin.stashbox.service.action.title.strategy.TitleActionStrategy
import ru.yanin.stashbox.service.state.StateService

@Service
class TitleActionServiceImpl(
    private val stateService: StateService,
    private val strategies: List<TitleActionStrategy>,
) : TitleActionService {
    companion object {
        private val log = LoggerFactory.getLogger(TitleActionServiceImpl::class.java)
    }

    override fun handleTitle(title: String, userId: Long): ActionWithTitleResponse {
        val state = stateService.loadCurrentState(userId).currentAction

        val strategy = strategies.firstOrNull { it.supports(state) }
        if (strategy == null) {
            log.error("Can not find strategy for state ${state.name}")
            return ActionWithTitleResponse(
                isActionWithSection = state.isSectionManagement,
                isActionWithItem = state.isItemManagement,
                answerMessage = MessageText.SORRY,
            )
        }
        val answerMessage = strategy.handle(title, userId)
        return ActionWithTitleResponse(
            isActionWithSection = state.isSectionManagement,
            isActionWithItem = state.isItemManagement,
            answerMessage = answerMessage,
        )
    }
}
