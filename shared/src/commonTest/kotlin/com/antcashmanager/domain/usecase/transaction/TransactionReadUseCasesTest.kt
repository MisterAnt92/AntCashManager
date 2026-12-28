package com.antcashmanager.domain.usecase.transaction

import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionSuggestions
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.testutil.BaseUseCaseTest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TransactionReadUseCasesTest : BaseUseCaseTest() {
    private val transactionRepository: TransactionRepository = mockk()
    private val settingsRepository: SettingsRepository = mockk()

    private val transaction = Transaction(
        id = 4L,
        title = "Coffee",
        amount = 2.5,
        category = "Food",
        type = TransactionType.EXPENSE,
        timestamp = 1_715_000_000_000L,
    )

    @Test
    fun getTransactionById_shouldReturnTransaction_whenRepositoryFindsIt() = runUnitTest {
        coEvery { transactionRepository.getTransactionById(4L) } returns transaction

        val result = GetTransactionByIdUseCase(transactionRepository, testDispatcher).invoke(4L).getOrThrow()

        assertEquals(transaction, result)
    }

    @Test
    fun getTransactionById_shouldReturnNull_whenRepositoryHasNoTransaction() = runUnitTest {
        coEvery { transactionRepository.getTransactionById(9L) } returns null

        val result = GetTransactionByIdUseCase(transactionRepository, testDispatcher).invoke(9L).getOrThrow()

        assertNull(result)
    }

    @Test
    fun getTransactionSuggestions_shouldEmitEmpty_whenSuggestionsDisabled() = runUnitTest {
        every { settingsRepository.getSuggestionsEnabled() } returns flowOf(false)
        every { settingsRepository.getSuggestionsClearedAt() } returns flowOf(null)

        val result = GetTransactionSuggestionsUseCase(transactionRepository, settingsRepository, testDispatcher)
            .invoke()
            .first()
            .getOrThrow()

        assertEquals(TransactionSuggestions(), result)
        coVerify(exactly = 0) { transactionRepository.getSuggestions(any()) }
    }

    @Test
    fun getTransactionSuggestions_shouldQueryFromClearedAt_whenEnabled() = runUnitTest {
        val suggestions = TransactionSuggestions(titles = listOf("Coffee"))
        every { settingsRepository.getSuggestionsEnabled() } returns flowOf(true)
        every { settingsRepository.getSuggestionsClearedAt() } returns flowOf(1_000L)
        coEvery { transactionRepository.getSuggestions(1_000L) } returns suggestions

        val result = GetTransactionSuggestionsUseCase(transactionRepository, settingsRepository, testDispatcher)
            .invoke()
            .first()
            .getOrThrow()

        assertEquals(suggestions, result)
    }
}
