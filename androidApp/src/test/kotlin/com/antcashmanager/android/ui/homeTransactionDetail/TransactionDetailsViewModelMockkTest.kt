package com.antcashmanager.android.ui.homeTransactionDetail

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.ui.screen.home.transactionDetail.TransactionDetailsViewModel
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.usecase.ShareTransactionUseCase
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Before
import org.junit.Test

class TransactionDetailsViewModelMockkTest : BaseUnitTest() {
    private lateinit var shareTransactionUseCase: ShareTransactionUseCase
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
        viewModel = TransactionDetailsViewModel(shareTransactionUseCase)
    }

    @Test
    fun shareTransaction_shouldDeliverFormattedText_whenTransactionIsExpense() =
        runViewModelTest {
            coEvery {
                shareTransactionUseCase(ShareTransactionUseCase.Params(expenseTransaction))
            } returns Result.success("formatted expense")
            val onShareText = mockk<(String) -> Unit>(relaxed = true)

            viewModel.shareTransaction(expenseTransaction, onShareText)
            advanceUntilIdle()

            verify(exactly = 1) { onShareText("formatted expense") }
        }

    @Test
    fun shareTransaction_shouldDeliverFormattedText_whenTransactionIsIncome() =
        runViewModelTest {
            coEvery {
                shareTransactionUseCase(ShareTransactionUseCase.Params(incomeTransaction))
            } returns Result.success("formatted income")
            val onShareText = mockk<(String) -> Unit>(relaxed = true)

            viewModel.shareTransaction(incomeTransaction, onShareText)
            advanceUntilIdle()

            verify(exactly = 1) { onShareText("formatted income") }
        }

    @Test
    fun shareTransaction_shouldNotDeliverText_whenFormattingFails() =
        runViewModelTest {
            coEvery {
                shareTransactionUseCase(ShareTransactionUseCase.Params(expenseTransaction))
            } returns Result.failure(IllegalStateException("format error"))
            val onShareText = mockk<(String) -> Unit>(relaxed = true)

            viewModel.shareTransaction(expenseTransaction, onShareText)
            advanceUntilIdle()

            verify(exactly = 0) { onShareText(any()) }
        }
}
