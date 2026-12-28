package com.antcashmanager.android.ui.screen.charts

import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import kotlin.math.abs

/**
 * Riepilogo di una transazione mostrato nel bottom sheet dei grafici.
 * Contiene solo ciò che serve alla UI: nessun dato utente finisce nei log analytics.
 */
data class TransactionSummary(
    val title: String,
    val amount: Double,
    val timestamp: Long,
    val isExpense: Boolean,
)

/**
 * Dati mostrati nel bottom sheet di dettaglio di una categoria/metodo di pagamento.
 * Calcolati dal ViewModel: la UI non fa calcoli di business.
 */
data class ChartDetailsData(
    val categoryName: String,
    val amount: Double,
    val percentage: Int,
    val colorHex: Long,
    val transactionCount: Int = 0,
    val averageAmount: Double = 0.0,
    val trend: TrendDirection = TrendDirection.NEUTRAL,
    val trendDeltaPercent: Double? = null,
    val largestTransaction: TransactionSummary? = null,
    val recentTransactions: List<TransactionSummary> = emptyList(),
)

internal fun Transaction.toSummary(): TransactionSummary =
    TransactionSummary(
        title = title.ifBlank { payee },
        amount = abs(amount),
        timestamp = timestamp,
        isExpense = type == TransactionType.EXPENSE,
    )
