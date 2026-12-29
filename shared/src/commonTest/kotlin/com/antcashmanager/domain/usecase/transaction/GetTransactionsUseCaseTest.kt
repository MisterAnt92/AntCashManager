package com.antcashmanager.domain.usecase.transaction

import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.TransactionRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Test per [GetTransactionsUseCase] con dispatcher injection e cancellazione.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GetTransactionsUseCaseTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var transactionsFlow: MutableStateFlow<List<Transaction>>
    private lateinit var useCase: GetTransactionsUseCase

    private val sampleTransactions =
        listOf(
            Transaction(
                id = 1L,
                title = "Salary",
                amount = 2500.0,
                category = "Work",
                type = TransactionType.INCOME,
                timestamp = 1000L,
            ),
            Transaction(
                id = 2L,
                title = "Groceries",
                amount = 85.50,
                category = "Food",
                type = TransactionType.EXPENSE,
                timestamp = 2000L,
            ),
        )

    private fun repositoryBackedBy(flow: MutableStateFlow<List<Transaction>>): TransactionRepository {
        val repository = mockk<TransactionRepository>()
        every { repository.getAllTransactions() } returns flow
        return repository
    }

    @BeforeTest
    fun setup() {
        transactionsFlow = MutableStateFlow(sampleTransactions)
        // UnconfinedTestDispatcher: emissione immediata senza advanceUntilIdle
        useCase =
            GetTransactionsUseCase(
                repositoryBackedBy(transactionsFlow),
                UnconfinedTestDispatcher(testDispatcher.scheduler),
            )
    }

    // ── Happy Path ───────────────────────────────────────────────────────────

    @Test
    fun invokeReturnsAllTransactionsFromRepository() =
        runTest {
            val result = useCase().first().getOrThrow()

            assertEquals(2, result.size)
            assertEquals("Salary", result[0].title)
            assertEquals("Groceries", result[1].title)
        }

    @Test
    fun invokeReturnsEmptyListWhenRepositoryHasNoTransactions() =
        runTest {
            val emptyUseCase =
                GetTransactionsUseCase(
                    repositoryBackedBy(MutableStateFlow(emptyList())),
                    UnconfinedTestDispatcher(testDispatcher.scheduler),
                )

            val result = emptyUseCase().first().getOrThrow()

            assertTrue(result.isEmpty())
        }

    @Test
    fun returnedTransactionsContainCorrectTypes() =
        runTest {
            val result = useCase().first().getOrThrow()

            assertEquals(TransactionType.INCOME, result[0].type)
            assertEquals(TransactionType.EXPENSE, result[1].type)
        }

    // ── Reattività ───────────────────────────────────────────────────────────

    @Test
    fun invokeReflectsRepositoryUpdatesReactively() =
        runTest(testDispatcher) {
            val reactiveFlow = MutableStateFlow<List<Transaction>>(emptyList())
            val reactiveUseCase =
                GetTransactionsUseCase(
                    repositoryBackedBy(reactiveFlow),
                    UnconfinedTestDispatcher(testDispatcher.scheduler),
                )
            val collected = mutableListOf<List<Transaction>>()

            val job = launch { reactiveUseCase().collect { collected.add(it.getOrThrow()) } }
            advanceUntilIdle()

            // Aggiorna il repository
            reactiveFlow.value = sampleTransactions
            advanceUntilIdle()

            assertEquals(2, collected.size)
            assertTrue(collected[0].isEmpty())
            assertEquals(2, collected[1].size)
            job.cancel()
        }

    // ── Dispatcher Injection ─────────────────────────────────────────────────

    @Test
    fun invokeWithStandardTestDispatcherRequiresAdvanceUntilIdle() =
        runTest(testDispatcher) {
            val standardUseCase =
                GetTransactionsUseCase(repositoryBackedBy(MutableStateFlow(sampleTransactions)), testDispatcher)
            var result: List<Transaction> = emptyList()

            val job = launch { standardUseCase().collect { result = it.getOrThrow() } }
            advanceUntilIdle()

            assertEquals(2, result.size)
            job.cancel()
        }

    // ── Cancellazione ────────────────────────────────────────────────────────

    @Test
    fun flowCollection_shouldBeCancellable() =
        runTest(testDispatcher) {
            val cancellableUseCase =
                GetTransactionsUseCase(repositoryBackedBy(MutableStateFlow(sampleTransactions)), testDispatcher)

            val job = launch { cancellableUseCase().collect { } }
            job.cancel()
            advanceUntilIdle()

            assertTrue(job.isCancelled)
        }
}
