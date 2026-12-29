package com.antcashmanager.domain.usecase.transaction

import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.TransactionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class DeleteTransactionUseCaseTest {
    private val sampleTransaction =
        Transaction(
            id = 1L,
            title = "Groceries",
            amount = 85.50,
            category = "Food",
            type = TransactionType.EXPENSE,
            timestamp = 1000L,
        )

    @Test
    fun invokeDeletesTransactionFromRepository() =
        runTest {
            val transactionRepository = mockk<TransactionRepository>()
            coEvery { transactionRepository.deleteTransaction(sampleTransaction) } returns Unit
            val useCase = DeleteTransactionUseCase(transactionRepository)

            useCase(sampleTransaction)

            coVerify(exactly = 1) { transactionRepository.deleteTransaction(sampleTransaction) }
        }

    @Test
    fun invokeDeletesOnlyTheSpecifiedTransaction() =
        runTest {
            val otherTransaction =
                Transaction(
                    id = 2L,
                    title = "Salary",
                    amount = 2500.0,
                    category = "Work",
                    type = TransactionType.INCOME,
                    timestamp = 2000L,
                )
            val transactionRepository = mockk<TransactionRepository>()
            coEvery { transactionRepository.deleteTransaction(sampleTransaction) } returns Unit
            val useCase = DeleteTransactionUseCase(transactionRepository)

            useCase(sampleTransaction)

            coVerify(exactly = 1) { transactionRepository.deleteTransaction(sampleTransaction) }
            coVerify(exactly = 0) { transactionRepository.deleteTransaction(otherTransaction) }
        }
}
