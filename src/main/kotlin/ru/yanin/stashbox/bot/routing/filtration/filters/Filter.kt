package ru.yanin.stashbox.bot.routing.filtration.filters

import org.telegram.telegrambots.meta.api.objects.Update

interface Filter {
    fun filter(update: Update): Boolean

    fun getFilterName(): String
}
