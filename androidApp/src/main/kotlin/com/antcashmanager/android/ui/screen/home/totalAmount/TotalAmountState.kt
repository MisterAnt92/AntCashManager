package com.antcashmanager.android.ui.screen.home.totalAmount

import com.antcashmanager.architecture.ErrorState
import com.antcashmanager.architecture.UIState
import com.antcashmanager.domain.model.RealBalanceEntry

/** UDF state for the Total Amount (Saldo Reale) screen. */
data class TotalAmountState(
    val totalBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val transactionCount: Int = 0,
    val realBalanceInput: String = "",
    val currentRealBalance: Double? = null,
    val history: List<RealBalanceEntry> = emptyList(),
    val showRealBalanceCard: Boolean = true,
    val saveSucceeded: Boolean = false,
    override val isLoading: Boolean = false,
    val errorState: ErrorState = ErrorState(),
) : UIState() {
    val difference: Double? = currentRealBalance?.let { it - totalBalance }

    val historyPreview: List<RealBalanceEntry> = history.take(TotalAmountConstant.HISTORY_PREVIEW_COUNT)

    val averageHistoricalDifference: Double? =
        history.takeIf { it.isNotEmpty() }?.map { it.amount - totalBalance }?.average()
}
