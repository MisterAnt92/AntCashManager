package com.antcashmanager.android.ui.screen.functionalityList

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsManager
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FunctionalityListViewModelTest : BaseUnitTest() {
    private val analyticsManager: AnalyticsManager = mockk(relaxed = true)

    private fun createViewModel() = FunctionalityListViewModel(analyticsManager = analyticsManager)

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

    @Test
    fun opened_shouldLogFunctionalityListOpenedEvent() =
        runViewModelTest {
            val viewModel = createViewModel()

            viewModel.emitEvent(FunctionalityListEvent.Opened)
            advanceUntilIdle()

            verify { analyticsManager.logEvent(eq(Events.FUNCTIONALITY_LIST_OPENED), any()) }
        }
}
