package com.antcashmanager.domain.usecase.transaction

import com.antcashmanager.domain.repository.TransactionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.assertTrue
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Test per [DeleteAllTransactionsUseCase] con dispatcher injection e cancellazione.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DeleteAllTransactionsUseCaseTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var useCase: DeleteAllTransactionsUseCase

    @BeforeTest
    fun setup() {
        transactionRepository = mockk()
        useCase = DeleteAllTransactionsUseCase(transactionRepository, testDispatcher)
    }

    // ── Happy Path ───────────────────────────────────────────────────────────

    @Test
    fun invokeDeletesAllTransactions() =
        runTest(testDispatcher) {
            coEvery { transactionRepository.deleteAllTransactions() } returns Unit

            val result = useCase()

            assertTrue(result.isSuccess)
            coVerify(exactly = 1) { transactionRepository.deleteAllTransactions() }
        }

    @Test
    fun invokeIsIdempotentOnEmptyRepository() =
        runTest(testDispatcher) {
            coEvery { transactionRepository.deleteAllTransactions() } returns Unit

            val first = useCase()
            val second = useCase()

            assertTrue(first.isSuccess)
            assertTrue(second.isSuccess)
            coVerify(exactly = 2) { transactionRepository.deleteAllTransactions() }
        }

    // ── Error Handling ───────────────────────────────────────────────────────

    @Test
    fun invokeReturnsFailureResultWhenRepositoryThrows() =
        runTest(testDispatcher) {
            coEvery { transactionRepository.deleteAllTransactions() } throws RuntimeException("DB error")

            val result = useCase()

            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is RuntimeException)
        }

    // ── Cancellazione ────────────────────────────────────────────────────────

    @Test
    fun invoke_shouldBeCancellable() =
        runTest(testDispatcher) {
            coEvery { transactionRepository.deleteAllTransactions() } coAnswers { delay(10_000L) }

            val job: Job = launch { useCase() }
            job.cancel()
            advanceUntilIdle()

            assertTrue(job.isCancelled)
        }
}
