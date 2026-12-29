package com.antcashmanager.data.repository

import com.antcashmanager.data.local.dao.RealBalanceDao
import com.antcashmanager.data.local.entity.RealBalanceEntryEntity
import com.antcashmanager.domain.model.RealBalanceEntry
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RealBalanceRepositoryImplTest {
    private lateinit var dao: RealBalanceDao
    private lateinit var repository: RealBalanceRepositoryImpl

    @Before
    fun setup() {
        dao = mockk()
        repository = RealBalanceRepositoryImpl(dao)
    }

    @Test
    fun getLatest_shouldMapEntityToDomain_whenDaoEmitsEntry() =
        runTest {
            val entity = RealBalanceEntryEntity(id = 1L, amount = 1450.0, note = "cash", createdAt = 1_000L)
            every { dao.getLatest() } returns flowOf(entity)

            val result = repository.getLatest().first()

            assertEquals(RealBalanceEntry(id = 1L, amount = 1450.0, note = "cash", createdAt = 1_000L), result)
        }

    @Test
    fun getLatest_shouldReturnNull_whenDaoEmitsNull() =
        runTest {
            every { dao.getLatest() } returns flowOf(null)

            val result = repository.getLatest().first()

            assertNull(result)
        }

    @Test
    fun getHistory_shouldMapEntitiesToDomain_whenDaoEmitsEntries() =
        runTest {
            val entities =
                listOf(
                    RealBalanceEntryEntity(id = 2L, amount = 1500.0, note = null, createdAt = 2_000L),
                    RealBalanceEntryEntity(id = 1L, amount = 1450.0, note = "cash", createdAt = 1_000L),
                )
            every { dao.getHistory() } returns flowOf(entities)

            val result = repository.getHistory().first()

            assertEquals(
                listOf(
                    RealBalanceEntry(id = 2L, amount = 1500.0, note = null, createdAt = 2_000L),
                    RealBalanceEntry(id = 1L, amount = 1450.0, note = "cash", createdAt = 1_000L),
                ),
                result,
            )
        }

    @Test
    fun addEntry_shouldInsertEntityWithGivenAmountAndNote_whenCalled() =
        runTest {
            coEvery { dao.insert(any()) } returns 1L

            repository.addEntry(amount = 1450.0, note = "cash")

            coVerify(exactly = 1) {
                dao.insert(match { it.amount == 1450.0 && it.note == "cash" })
            }
        }

    @Test
    fun deleteAll_shouldCallDao_whenCalled() =
        runTest {
            coEvery { dao.deleteAll() } just Runs

            repository.deleteAll()

            coVerify(exactly = 1) { dao.deleteAll() }
        }
}
