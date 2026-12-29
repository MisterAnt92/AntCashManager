package com.antcashmanager.android.work

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import co.touchlab.kermit.Logger
import java.util.concurrent.TimeUnit

/**
 * Gestisce lo scheduling del controllo giornaliero delle transazioni ricorrenti scadute via
 * WorkManager. A differenza del backup automatico, non è una funzionalità opt-in: va
 * schedulata una sola volta all'avvio dell'app con [ExistingPeriodicWorkPolicy.KEEP], per non
 * resettare l'intervallo ad ogni avvio.
 */
class RecurringTransactionsScheduler(
    private val application: Application,
) {
    companion object {
        private const val UNIQUE_WORK_NAME = "recurring_transactions_check"
        private const val INTERVAL_HOURS = 24L
    }

    fun schedule() {
        try {
            Logger.d(tag = "RecurringTransactionsScheduler") { "Scheduling recurring transactions check" }

            val workRequest =
                PeriodicWorkRequestBuilder<RecurringTransactionsWorker>(
                    INTERVAL_HOURS,
                    TimeUnit.HOURS,
                ).build()

            WorkManager.getInstance(application).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest,
            )
        } catch (e: Exception) {
            Logger.e(tag = "RecurringTransactionsScheduler") { "Error scheduling recurring transactions check: ${e.message}" }
        }
    }
}
