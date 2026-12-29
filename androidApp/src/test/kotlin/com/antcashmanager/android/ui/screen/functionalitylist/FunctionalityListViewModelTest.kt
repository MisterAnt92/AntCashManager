package com.antcashmanager.android.ui.screen.functionalitylist

import com.antcashmanager.android.BaseUnitTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FunctionalityListViewModelTest : BaseUnitTest() {
    private fun createViewModel() = FunctionalityListViewModel()

    @Test
    fun toggleCategory_shouldExpandCategory_whenCollapsed() =
        runViewModelTest {
            val viewModel = createViewModel()

            viewModel.emitEvent(FunctionalityListEvent.ToggleCategory("transactions"))
            advanceUntilIdle()

            assertEquals(setOf("transactions"), viewModel.state.value.expandedCategoryIds)
        }

    @Test
    fun toggleCategory_shouldCollapseCategory_whenExpanded() =
        runViewModelTest {
            val viewModel = createViewModel()
            viewModel.emitEvent(FunctionalityListEvent.ToggleCategory("transactions"))
            advanceUntilIdle()

            viewModel.emitEvent(FunctionalityListEvent.ToggleCategory("transactions"))
            advanceUntilIdle()

            assertEquals(emptySet<String>(), viewModel.state.value.expandedCategoryIds)
        }

    @Test
    fun toggleCategory_shouldKeepMultipleCategoriesExpanded_whenTogglingDifferentCategories() =
        runViewModelTest {
            val viewModel = createViewModel()

            viewModel.emitEvent(FunctionalityListEvent.ToggleCategory("transactions"))
            viewModel.emitEvent(FunctionalityListEvent.ToggleCategory("categories"))
            advanceUntilIdle()

            assertEquals(setOf("transactions", "categories"), viewModel.state.value.expandedCategoryIds)
        }
}
