package ru.yanin.stashbox.bot.routing.filtration

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import ru.yanin.stashbox.bot.routing.filtration.filters.Filter
import ru.yanin.stashbox.error.FiltersArrayIsEmptyError
import ru.yanin.stashbox.error.PathAlreadyInRegistryError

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
        val firstFilter = getFilter("Filter1")
        val secondFilter = getFilter("Filter2")
        val thirdFilter = getFilter("Filter3")

        val result = subject.excludeFiltersFor(path1, firstFilter, secondFilter, thirdFilter)
            .excludeFiltersFor(path2, firstFilter, secondFilter)

        assertThat(result::class.java).isSameAs(DefaultRequestMatchingRegistry::class.java)
        assertThat(result.getFilterNames(path1))
            .isEqualTo(listOf(firstFilter.getFilterName(), secondFilter.getFilterName(), thirdFilter.getFilterName()))
        assertThat(result.getFilterNames(path2))
            .isEqualTo(listOf(firstFilter.getFilterName(), secondFilter.getFilterName()))
    }

    @Test
    fun `should fail when add exclusion for same path`() {
        val path = "/start"
        val firstFilter = getFilter("Filter1")
        val secondFilter = getFilter("Filter2")
        val thirdFilter = getFilter("Filter3")

        val result = subject.excludeFiltersFor(path, firstFilter)

        assertThatThrownBy {
            result.excludeFiltersFor(path, secondFilter, thirdFilter)
        }
            .isInstanceOf(PathAlreadyInRegistryError::class.java)
            .hasMessageContaining(path)
    }

    @Test
    fun `should fail when filters were not passed`() {
        val path = "/start"

        assertThatThrownBy {
            subject.excludeFiltersFor(path)
        }
            .isInstanceOf(FiltersArrayIsEmptyError::class.java)
    }

    @Test
    fun `should add record with distinct excluded filters for path`() {
        val path = "/start"
        val firstFilter = getFilter("Filter1")
        val secondFilter = getFilter("Filter2")

        val result = subject.excludeFiltersFor(path, firstFilter, secondFilter, firstFilter)

        assertThat(result::class.java).isSameAs(DefaultRequestMatchingRegistry::class.java)
        assertThat(result.getFilterNames(path))
            .isEqualTo(listOf(firstFilter.getFilterName(), secondFilter.getFilterName()))
    }

    @Test
    fun `should empty list if path dont exist in registry`() {
        assertThat(subject.getFilterNames("path")).isEmpty()
    }

    private fun getFilter(name: String): Filter =
        mock(Filter::class.java).also { filter ->
            `when`(filter.getFilterName()).thenReturn(name)
        }
}
