package com.antcashmanager.android.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import co.touchlab.kermit.Logger
import com.antcashmanager.android.domain.usecase.transaction.GenerateDueRecurringTransactionsUseCase
import com.antcashmanager.domain.service.WidgetUpdateNotifier
import kotlinx.coroutines.CancellationException
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Worker periodico che genera automaticamente la prossima occorrenza delle transazioni
 * ricorrenti scadute, tramite [GenerateDueRecurringTransactionsUseCase]. Vedi quella classe per
 * la logica di "una occorrenza per serie per esecuzione".
 */
class RecurringTransactionsWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params),
    KoinComponent {
    private val generateDueRecurringTransactionsUseCase: GenerateDueRecurringTransactionsUseCase by inject()
    private val widgetUpdateNotifier: WidgetUpdateNotifier by inject()

    override suspend fun doWork(): Result =
        try {
            val generatedCount = generateDueRecurringTransactionsUseCase().getOrThrow()
            Logger.d(tag = "RecurringTransactionsWorker") { "Generated $generatedCount recurring transaction(s)" }
            if (generatedCount > 0) {
                widgetUpdateNotifier.notifyTransactionsChanged()
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e(tag = "RecurringTransactionsWorker") { "Error generating recurring transactions: ${e.message}" }
            Result.retry()
        }
}
