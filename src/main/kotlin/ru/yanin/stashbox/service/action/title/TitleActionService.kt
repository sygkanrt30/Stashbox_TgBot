package ru.yanin.stashbox.service.action.title

import ru.yanin.stashbox.dto.ActionWithTitleResponse

interface TitleActionService {
    fun handleTitle(title: String, userId: Long): ActionWithTitleResponse
}
