package ru.yanin.stashbox.bot.routing.filtration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.bot.routing.filtration.filters.Filter

@Tag("unit")
class DefaultFilterChainTest {
    private val firstFilter = FirstFilter()
    private val secondFilter = SecondFilter()
    private val thirdFilter = ThirdFilter()
    private lateinit var registry: DefaultRequestMatchingRegistry
    private lateinit var subject: DefaultFilterChain

    @BeforeEach
    fun setUp() {
        registry = DefaultRequestMatchingRegistry()
        subject = DefaultFilterChain(listOf(firstFilter, secondFilter, thirdFilter), registry)
    }

    @Test
    fun `getFilters returns all filters in original order`() {
        assertThat(subject.getFilters()).containsExactly(firstFilter, secondFilter, thirdFilter)
    }

    @Test
    fun `getFiltersFor returns all filters when path is null`() {
        registry.excludeFiltersFor("/start", FirstFilter::class)

        assertThat(subject.getFiltersFor(null)).containsExactly(firstFilter, secondFilter, thirdFilter)
    }

    @Test
    fun `getFiltersFor returns all filters when path is not registered`() {
        registry.excludeFiltersFor("/start", FirstFilter::class)

        assertThat(subject.getFiltersFor("/unknown")).containsExactly(firstFilter, secondFilter, thirdFilter)
    }

    @Test
    fun `getFiltersFor excludes filters registered for path`() {
        registry.excludeFiltersFor("/start", FirstFilter::class, ThirdFilter::class)

        assertThat(subject.getFiltersFor("/start")).containsExactly(secondFilter)
    }

    @Test
    fun `getFiltersFor ignores path case`() {
        registry.excludeFiltersFor("/start", FirstFilter::class)

        assertThat(subject.getFiltersFor("/START")).containsExactly(secondFilter, thirdFilter)
    }

    private class FirstFilter : Filter {
        override fun filter(update: Update): Boolean = true

        override fun getFilterName(): String = javaClass.simpleName
    }

    private class SecondFilter : Filter {
        override fun filter(update: Update): Boolean = true

        override fun getFilterName(): String = javaClass.simpleName
    }

    private class ThirdFilter : Filter {
        override fun filter(update: Update): Boolean = true

        override fun getFilterName(): String = javaClass.simpleName
    }
}
