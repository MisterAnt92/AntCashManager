package com.antcashmanager.domain.usecase.realBalance

import com.antcashmanager.domain.model.RealBalanceEntry
import com.antcashmanager.domain.repository.RealBalanceRepository
import com.antcashmanager.testutil.BaseUseCaseTest
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RealBalanceUseCasesTest : BaseUseCaseTest() {
    private val repository: RealBalanceRepository = mockk()
    private val entry = RealBalanceEntry(id = 1L, amount = 1450.0, note = null, createdAt = 1_000L)

    @Test
    fun getLatestRealBalance_shouldEmitRepositoryLatest_whenCalled() = runUnitTest {
        every { repository.getLatest() } returns flowOf(entry)

        val result = GetLatestRealBalanceUseCase(repository, testDispatcher).invoke().first().getOrThrow()

        assertEquals(entry, result)
    }

    @Test
    fun getLatestRealBalance_shouldEmitNull_whenNoEntryExists() = runUnitTest {
        every { repository.getLatest() } returns flowOf(null)

        val result = GetLatestRealBalanceUseCase(repository, testDispatcher).invoke().first().getOrThrow()

        assertNull(result)
    }

    @Test
    fun getRealBalanceHistory_shouldEmitRepositoryHistory_whenCalled() = runUnitTest {
        every { repository.getHistory() } returns flowOf(listOf(entry))

        val result = GetRealBalanceHistoryUseCase(repository, testDispatcher).invoke().first().getOrThrow()

        assertEquals(listOf(entry), result)
    }

    @Test
    fun setRealBalance_shouldAddEntry_whenCalled() = runUnitTest {
        coEvery { repository.addEntry(amount = 1450.0, note = "nota") } just Runs

        SetRealBalanceUseCase(repository, testDispatcher)
            .invoke(SetRealBalanceUseCase.Params(amount = 1450.0, note = "nota"))
            .getOrThrow()

        coVerify(exactly = 1) { repository.addEntry(amount = 1450.0, note = "nota") }
    }

    @Test
    fun deleteAllRealBalanceEntries_shouldDeleteAll_whenCalled() = runUnitTest {
        coEvery { repository.deleteAll() } just Runs

        DeleteAllRealBalanceEntriesUseCase(repository, testDispatcher).invoke().getOrThrow()

        coVerify(exactly = 1) { repository.deleteAll() }
    }
}
