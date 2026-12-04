package ru.yanin.stashbox.bot.routing.filtration

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.telegram.telegrambots.meta.api.objects.Update
import ru.yanin.stashbox.bot.routing.filtration.filters.Filter
import ru.yanin.stashbox.error.FiltersArrayIsEmptyError
import ru.yanin.stashbox.error.PathAlreadyInRegistryError

@Tag("unit")
class DefaultRequestMatchingRegistryTest {
    private lateinit var subject: DefaultRequestMatchingRegistry

    @BeforeEach
    fun setup() {
        subject = DefaultRequestMatchingRegistry()
    }

    @Test
    fun `should add record with excluded filters for path`() {
        val path1 = "/start"
        val path2 = "/path"

        val result = subject.excludeFiltersFor(path1, FirstFilter::class, SecondFilter::class, ThirdFilter::class)
            .excludeFiltersFor(path2, FirstFilter::class, SecondFilter::class)

        assertThat(result::class.java).isSameAs(DefaultRequestMatchingRegistry::class.java)
        assertThat(result.getExcludedFilters(path1))
            .containsExactlyInAnyOrder(FirstFilter::class, SecondFilter::class, ThirdFilter::class)
        assertThat(result.getExcludedFilters(path2))
            .containsExactlyInAnyOrder(FirstFilter::class, SecondFilter::class)
    }

    @Test
    fun `should fail when add exclusion for same path`() {
        val path = "/start"

        val result = subject.excludeFiltersFor(path, FirstFilter::class)

        assertThatThrownBy {
            result.excludeFiltersFor(path, SecondFilter::class, ThirdFilter::class)
        }
            .isInstanceOf(PathAlreadyInRegistryError::class.java)
            .hasMessageContaining(path)
    }

    @Test
    fun `should fail when add exclusion for same path in different case`() {
        val result = subject.excludeFiltersFor("/start", FirstFilter::class)

        assertThatThrownBy {
            result.excludeFiltersFor("/START", SecondFilter::class)
        }
            .isInstanceOf(PathAlreadyInRegistryError::class.java)
    }

    @Test
    fun `should fail when filters were not passed`() {
        assertThatThrownBy {
            subject.excludeFiltersFor("/start")
        }
            .isInstanceOf(FiltersArrayIsEmptyError::class.java)
    }

    @Test
    fun `should add record with distinct excluded filters for path`() {
        val path = "/start"

        val result = subject.excludeFiltersFor(path, FirstFilter::class, SecondFilter::class, FirstFilter::class)

        assertThat(result.getExcludedFilters(path))
            .containsExactlyInAnyOrder(FirstFilter::class, SecondFilter::class)
    }

    @Test
    fun `should return empty set if path doesn't exist in registry`() {
        assertThat(subject.getExcludedFilters("path")).isEmpty()
    }

    @Test
    fun `should find excluded filters ignoring case`() {
        subject.excludeFiltersFor("/start", FirstFilter::class)

        assertThat(subject.getExcludedFilters("/START")).containsExactly(FirstFilter::class)
    }

    @Test
    fun `should check whether filter is excluded for path`() {
        subject.excludeFiltersFor("/start", FirstFilter::class)

        assertThat(subject.isExcluded("/start", FirstFilter::class)).isTrue()
        assertThat(subject.isExcluded("/start", SecondFilter::class)).isFalse()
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
