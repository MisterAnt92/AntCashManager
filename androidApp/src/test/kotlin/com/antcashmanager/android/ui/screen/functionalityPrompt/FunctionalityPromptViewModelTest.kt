package com.antcashmanager.android.ui.screen.functionalityPrompt

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FunctionalityPromptViewModelTest : BaseUnitTest() {
    private val setHasSeenFunctionalityPromptUseCase: SetSettingUseCase<Boolean> = mockk()
    private val getTransactionsUseCase: GetTransactionsUseCase = mockk()
    private val analyticsManager: AnalyticsManager = mockk(relaxed = true)

    private fun createViewModel() =
        FunctionalityPromptViewModel(
            setHasSeenFunctionalityPromptUseCase = setHasSeenFunctionalityPromptUseCase,
            getTransactionsUseCase = getTransactionsUseCase,
            analyticsManager = analyticsManager,
            dispatcher = testDispatcher,
        )

    @Test
    fun checkPrompt_shouldShowPrompt_whenUserHasNoTransactions() =
        runViewModelTest {
            every { getTransactionsUseCase() } returns flowOf(Result.success(emptyList()))
            coEvery { setHasSeenFunctionalityPromptUseCase(any()) } returns Result.success(Unit)
            val viewModel = createViewModel()

            viewModel.emitEvent(FunctionalityPromptEvent.CheckPrompt)
            advanceUntilIdle()

            assertTrue(viewModel.state.value.shouldShowPrompt)
            assertFalse(viewModel.state.value.isResolved)
        }

    @Test
    fun checkPrompt_shouldMarkSeenWithoutShowingPrompt_whenUserAlreadyHasTransactions() =
        runViewModelTest {
            val transaction =
                Transaction(
                    id = 1,
                    title = "Groceries",
                    amount = 42.0,
                    category = "Food",
                    type = TransactionType.EXPENSE,
                    timestamp = 1_700_000_000_000L,
                )
            every { getTransactionsUseCase() } returns flowOf(Result.success(listOf(transaction)))
            coEvery { setHasSeenFunctionalityPromptUseCase(any()) } returns Result.success(Unit)
            val viewModel = createViewModel()

            viewModel.emitEvent(FunctionalityPromptEvent.CheckPrompt)
            advanceUntilIdle()

            assertFalse(viewModel.state.value.shouldShowPrompt)
            assertTrue(viewModel.state.value.isResolved)
            coVerify { setHasSeenFunctionalityPromptUseCase(true) }
        }

    @Test
    fun accept_shouldHidePromptAndMarkSeen() =
        runViewModelTest {
            coEvery { setHasSeenFunctionalityPromptUseCase(any()) } returns Result.success(Unit)
            val viewModel = createViewModel()

            viewModel.emitEvent(FunctionalityPromptEvent.Accept)
            advanceUntilIdle()

            assertFalse(viewModel.state.value.shouldShowPrompt)
            assertTrue(viewModel.state.value.isResolved)
            coVerify { setHasSeenFunctionalityPromptUseCase(true) }
        }

    @Test
    fun dismiss_shouldHidePromptAndMarkSeen() =
        runViewModelTest {
            coEvery { setHasSeenFunctionalityPromptUseCase(any()) } returns Result.success(Unit)
            val viewModel = createViewModel()

            viewModel.emitEvent(FunctionalityPromptEvent.Dismiss)
            advanceUntilIdle()

            assertFalse(viewModel.state.value.shouldShowPrompt)
            assertTrue(viewModel.state.value.isResolved)
            coVerify { setHasSeenFunctionalityPromptUseCase(true) }
        }
}
