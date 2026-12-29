package com.antcashmanager.domain.usecase.transaction

import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.TransactionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class InsertTransactionUseCaseTest {
    private val sampleTransaction =
        Transaction(
            title = "Pranzo",
            amount = 12.0,
            category = "Cibo",
            type = TransactionType.EXPENSE,
            timestamp = 1000L,
            tags = "#pizza, pizza",
        )

    @Test
    fun invokeNormalizesTags_beforeInsertingIntoRepository() =
        runTest {
            val transactionRepository = mockk<TransactionRepository>()
            coEvery { transactionRepository.insertTransaction(any()) } returns 1L
            val useCase = InsertTransactionUseCase(transactionRepository)

            useCase(sampleTransaction)

            coVerify(exactly = 1) {
                transactionRepository.insertTransaction(match { it.tags == "pizza" })
            }
        }
}
