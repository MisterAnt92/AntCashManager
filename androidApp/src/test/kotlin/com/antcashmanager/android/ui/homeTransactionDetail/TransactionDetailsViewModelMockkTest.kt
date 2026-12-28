package com.antcashmanager.android.ui.homeTransactionDetail

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.ui.screen.home.transactionDetail.TransactionDetailsEvent
import com.antcashmanager.android.ui.screen.home.transactionDetail.TransactionDetailsViewModel
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.usecase.transaction.ShareTransactionUseCase
import com.antcashmanager.android.analytics.AnalyticsManager
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TransactionDetailsViewModelMockkTest : BaseUnitTest() {
    private lateinit var shareTransactionUseCase: ShareTransactionUseCase
    private lateinit var analyticsManager: AnalyticsManager
    private lateinit var viewModel: TransactionDetailsViewModel

    private val expenseTransaction =
        Transaction(
            id = 1L,
            title = "Groceries",
            amount = 42.0,
            category = "Food",
            type = TransactionType.EXPENSE,
            timestamp = 1_700_000_000_000L,
        )

    private val incomeTransaction = expenseTransaction.copy(type = TransactionType.INCOME)

    @Before
    fun setup() {
        shareTransactionUseCase = mockk()
        analyticsManager = mockk(relaxed = true)
        viewModel = TransactionDetailsViewModel(shareTransactionUseCase, analyticsManager)
    }

    @Test
    fun shareTransactionEvent_shouldEmitFormattedText_whenTransactionIsExpense() =
        runViewModelTest {
            coEvery {
                shareTransactionUseCase(ShareTransactionUseCase.Params(expenseTransaction))
            } returns Result.success("formatted expense")
            val shared = mutableListOf<String>()
            val collector = launch { viewModel.state.collect { st -> st.pendingShareText?.let { shared.add(it); viewModel.emitEvent(TransactionDetailsEvent.ShareTextConsumedEvent) } } }

            viewModel.emitEvent(TransactionDetailsEvent.ShareTransactionEvent(expenseTransaction))
            advanceUntilIdle()

            assertEquals(listOf("formatted expense"), shared)
            collector.cancel()
        }

    @Test
    fun shareTransactionEvent_shouldEmitFormattedText_whenTransactionIsIncome() =
        runViewModelTest {
            coEvery {
                shareTransactionUseCase(ShareTransactionUseCase.Params(incomeTransaction))
            } returns Result.success("formatted income")
            val shared = mutableListOf<String>()
            val collector = launch { viewModel.state.collect { st -> st.pendingShareText?.let { shared.add(it); viewModel.emitEvent(TransactionDetailsEvent.ShareTextConsumedEvent) } } }

            viewModel.emitEvent(TransactionDetailsEvent.ShareTransactionEvent(incomeTransaction))
            advanceUntilIdle()

            assertEquals(listOf("formatted income"), shared)
            collector.cancel()
        }

    @Test
    fun shareTransactionEvent_shouldEmitNothing_whenFormattingFails() =
        runViewModelTest {
            coEvery {
                shareTransactionUseCase(ShareTransactionUseCase.Params(expenseTransaction))
            } returns Result.failure(IllegalStateException("format error"))
            val shared = mutableListOf<String>()
            val collector = launch { viewModel.state.collect { st -> st.pendingShareText?.let { shared.add(it); viewModel.emitEvent(TransactionDetailsEvent.ShareTextConsumedEvent) } } }

            viewModel.emitEvent(TransactionDetailsEvent.ShareTransactionEvent(expenseTransaction))
            advanceUntilIdle()

            assertTrue(shared.isEmpty())
            collector.cancel()
        }
}
