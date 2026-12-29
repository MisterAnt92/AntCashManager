package com.antcashmanager.android.domain.usecase.transaction

import com.antcashmanager.domain.model.RecurrenceInterval
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import java.util.Calendar

/**
 * Genera automaticamente la prossima occorrenza delle transazioni ricorrenti ([Transaction.isRecurring])
 * la cui scadenza (data dell'ultima occorrenza + [Transaction.recurrenceInterval]) è già passata.
 *
 * Le transazioni ricorrenti non hanno un id di "serie" esplicito: un gruppo di occorrenze della
 * stessa ricorrenza è identificato per titolo+categoria+tipo+importo+intervallo+metodo di
 * pagamento. Per ogni serie si genera **al massimo una** nuova occorrenza per esecuzione, a
 * partire dall'occorrenza più recente della serie: se l'utente non apre l'app per mesi, le
 * occorrenze mancanti vengono recuperate una alla volta nelle esecuzioni successive del worker,
 * invece di creare un'esplosione di transazioni in un colpo solo.
 */
public class GenerateDueRecurringTransactionsUseCase(
    private val transactionRepository: TransactionRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<Int>(dispatcher) {
    override suspend fun execute(params: Unit): Int {
        val recurringTransactions = transactionRepository.getRecurringTransactions().first()
        val now = System.currentTimeMillis()

        val series = recurringTransactions.groupBy { seriesKey(it) }

        var generatedCount = 0
        for (occurrences in series.values) {
            val lastOccurrence = occurrences.maxByOrNull { it.timestamp } ?: continue
            val interval = parseInterval(lastOccurrence.recurrenceInterval) ?: continue
            val nextTimestamp = addInterval(lastOccurrence.timestamp, interval)

            if (nextTimestamp <= now) {
                transactionRepository.insertTransaction(
                    lastOccurrence.copy(id = 0, timestamp = nextTimestamp),
                )
                generatedCount++
            }
        }
        return generatedCount
    }

    private fun seriesKey(transaction: Transaction): String =
        listOf(
            transaction.title,
            transaction.category,
            transaction.type.name,
            transaction.amount.toString(),
            transaction.recurrenceInterval,
            transaction.paymentType.name,
        ).joinToString("|")

    private fun parseInterval(raw: String): RecurrenceInterval? =
        runCatching { RecurrenceInterval.valueOf(raw) }.getOrNull()

    private fun addInterval(
        timestamp: Long,
        interval: RecurrenceInterval,
    ): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        when (interval) {
            RecurrenceInterval.DAILY -> calendar.add(Calendar.DAY_OF_YEAR, 1)
            RecurrenceInterval.WEEKLY -> calendar.add(Calendar.DAY_OF_YEAR, 7)
            RecurrenceInterval.MONTHLY -> calendar.add(Calendar.MONTH, 1)
            RecurrenceInterval.YEARLY -> calendar.add(Calendar.YEAR, 1)
        }
        return calendar.timeInMillis
    }
}
