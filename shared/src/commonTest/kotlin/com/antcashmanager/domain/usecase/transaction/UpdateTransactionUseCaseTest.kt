package com.antcashmanager.domain.usecase.transaction

import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.TransactionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class UpdateTransactionUseCaseTest {
    private val sampleTransaction =
        Transaction(
            id = 1L,
            title = "Pranzo",
            amount = 12.0,
            category = "Cibo",
            type = TransactionType.EXPENSE,
            timestamp = 1000L,
            tags = "bolletta, #bolletta",
        )

    @Test
    fun invokeNormalizesTags_beforeUpdatingRepository() =
        runTest {
            val transactionRepository = mockk<TransactionRepository>()
            coEvery { transactionRepository.updateTransaction(any()) } returns Unit
            val useCase = UpdateTransactionUseCase(transactionRepository)

            useCase(sampleTransaction)

            coVerify(exactly = 1) {
                transactionRepository.updateTransaction(match { it.tags == "bolletta" })
            }
        }
}
