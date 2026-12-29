package com.antcashmanager.android.domain.usecase.transaction

import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.TransactionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class GenerateDueRecurringTransactionsUseCaseTest {
    private val transactionRepository: TransactionRepository = mockk()
    private val useCase = GenerateDueRecurringTransactionsUseCase(transactionRepository)

    private fun recurringTransaction(
        timestamp: Long,
        recurrenceInterval: String = "MONTHLY",
        title: String = "Bolletta Tim",
    ) = Transaction(
        id = 1,
        title = title,
        amount = -23.0,
        category = "Bollette",
        type = TransactionType.EXPENSE,
        timestamp = timestamp,
        isRecurring = true,
        recurrenceInterval = recurrenceInterval,
        paymentType = PaymentType.CASH,
    )

    private fun daysAgo(days: Int): Long = System.currentTimeMillis() - days * 24 * 60 * 60 * 1000L

    @Test
    fun generatesNextOccurrence_whenMonthlyRecurrenceIsOverdue() =
        runTest {
            val lastOccurrence = recurringTransaction(timestamp = daysAgo(40))
            every { transactionRepository.getRecurringTransactions() } returns flowOf(listOf(lastOccurrence))
            val insertedSlot = slot<Transaction>()
            coEvery { transactionRepository.insertTransaction(capture(insertedSlot)) } returns 2L

            val count = useCase().getOrThrow()

            assertEquals(1, count)
            coVerify(exactly = 1) { transactionRepository.insertTransaction(any()) }
            assertEquals(0L, insertedSlot.captured.id)
            assertEquals("Bolletta Tim", insertedSlot.captured.title)
            assertEquals(true, insertedSlot.captured.timestamp > lastOccurrence.timestamp)
        }

    @Test
    fun doesNotGenerate_whenMonthlyRecurrenceIsNotYetDue() =
        runTest {
            val lastOccurrence = recurringTransaction(timestamp = daysAgo(5))
            every { transactionRepository.getRecurringTransactions() } returns flowOf(listOf(lastOccurrence))

            val count = useCase().getOrThrow()

            assertEquals(0, count)
            coVerify(exactly = 0) { transactionRepository.insertTransaction(any()) }
        }

    @Test
    fun generatesOnlyOneOccurrence_perSeries_evenWhenFarOverdue() =
        runTest {
            // Mensile, ultima occorrenza 400 giorni fa: più mensilità sarebbero scadute, ma una
            // sola esecuzione del worker genera al massimo una nuova occorrenza per serie.
            val lastOccurrence = recurringTransaction(timestamp = daysAgo(400))
            every { transactionRepository.getRecurringTransactions() } returns flowOf(listOf(lastOccurrence))
            coEvery { transactionRepository.insertTransaction(any()) } returns 2L

            val count = useCase().getOrThrow()

            assertEquals(1, count)
            coVerify(exactly = 1) { transactionRepository.insertTransaction(any()) }
        }

    @Test
    fun picksLatestOccurrence_asSeriesAnchor_whenSeriesHasMultipleEntries() =
        runTest {
            val older = recurringTransaction(timestamp = daysAgo(70))
            val newer = recurringTransaction(timestamp = daysAgo(10))
            every { transactionRepository.getRecurringTransactions() } returns flowOf(listOf(older, newer))

            val count = useCase().getOrThrow()

            // Dall'occorrenza più recente (10 giorni fa) la prossima mensilità non è ancora
            // scaduta: nessuna nuova transazione deve essere generata.
            assertEquals(0, count)
            coVerify(exactly = 0) { transactionRepository.insertTransaction(any()) }
        }

    @Test
    fun ignoresSeries_whenRecurrenceIntervalIsInvalid() =
        runTest {
            val lastOccurrence = recurringTransaction(timestamp = daysAgo(400), recurrenceInterval = "UNKNOWN")
            every { transactionRepository.getRecurringTransactions() } returns flowOf(listOf(lastOccurrence))

            val count = useCase().getOrThrow()

            assertEquals(0, count)
            coVerify(exactly = 0) { transactionRepository.insertTransaction(any()) }
        }

    @Test
    fun treatsDifferentTitles_asSeparateSeries() =
        runTest {
            val first = recurringTransaction(timestamp = daysAgo(40), title = "Bolletta Tim")
            val second = recurringTransaction(timestamp = daysAgo(40), title = "Bolletta Hera")
            every { transactionRepository.getRecurringTransactions() } returns flowOf(listOf(first, second))
            coEvery { transactionRepository.insertTransaction(any()) } returns 2L

            val count = useCase().getOrThrow()

            assertEquals(2, count)
        }

    @Test
    fun generatesNextOccurrence_whenYearlyRecurrenceIsOverdue() =
        runTest {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.YEAR, -1)
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            val lastOccurrence = recurringTransaction(timestamp = calendar.timeInMillis, recurrenceInterval = "YEARLY")
            every { transactionRepository.getRecurringTransactions() } returns flowOf(listOf(lastOccurrence))
            coEvery { transactionRepository.insertTransaction(any()) } returns 2L

            val count = useCase().getOrThrow()

            assertEquals(1, count)
        }
}
