package com.antcashmanager.android.ui.screen.home

import com.antcashmanager.architecture.ErrorState
import com.antcashmanager.architecture.UIState
import com.antcashmanager.android.ui.mapper.TransactionUi
import com.antcashmanager.android.ui.screen.home.model.HomeTopCardType
import com.antcashmanager.domain.model.MealVoucherSummary
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionDisplayType
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.android.ui.screen.charts.TrendDirection
import kotlin.math.abs
import com.antcashmanager.android.ui.screen.common.DateRangePreset

/**
 * UI State for Home screen. Derived values are computed once per emission so the screen
 * only reads them.
 */
data class HomeState(
    val transactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val recentTransactions: List<TransactionUi> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val balanceByPaymentType: Map<PaymentType, Double> = emptyMap(),
    override val isLoading: Boolean = false,
    val selectedPresetIndex: Int = HomeConstant.DEFAULT_PRESET_INDEX,
    val dateRangeFrom: Long = System.currentTimeMillis() - HomeConstant.ONE_WEEK_MS,
    val dateRangeTo: Long = System.currentTimeMillis(),
    val selectedTransaction: Transaction? = null,
    val searchQuery: String = "",
    val isSearchExpanded: Boolean = false,
    val searchSuggestions: List<String> = emptyList(),
    // Settings (populated by HomeViewModel from SettingsRepository)
    val topCardsOrder: List<HomeTopCardType> = HomeTopCardType.defaultOrder,
    val editingTopCardsOrder: List<HomeTopCardType>? = null,
    val dateFilterExpanded: Boolean = false,
    val showPaymentTypeBreakdown: Boolean = false,
    val showQuickInsightsCard: Boolean = true,
    val showRealBalanceCard: Boolean = true,
    val realBalance: Double? = null,
    val reduceMotion: Boolean = false,
    val transactionDisplayType: TransactionDisplayType = TransactionDisplayType.TREND,
    val mealVoucherSummary: MealVoucherSummary? = null,
    // Error handling (FASE 5: Error Feedback UX)
    val errorState: ErrorState = ErrorState(),
    val previousPeriodIncome: Double = 0.0,
    val previousPeriodExpense: Double = 0.0,
    val savingsGoalRate: Float = 20f,
) : UIState() {
    /** Top cards actually rendered: Quick Insights is dropped when its setting is off, Meal Vouchers when no data. */
    val visibleTopCards: List<HomeTopCardType> =
        topCardsOrder
            .filterNot { it == HomeTopCardType.QUICK_INSIGHTS && !showQuickInsightsCard }
            .filterNot { it == HomeTopCardType.MEAL_VOUCHERS && mealVoucherSummary == null }

    val isTopCardsOrderDialogVisible: Boolean get() = editingTopCardsOrder != null

    val netBalance: Double = balance

    val transactionCount: Int = filteredTransactions.size

    /** Average absolute amount per transaction in the current filter. */
    val averageAmount: Double = averageAmountOf(totalIncome, totalExpense, transactionCount)

    val dailyAverageExpense: Double = dailyAverageExpenseOf(totalExpense, dateRangeFrom, dateRangeTo)

    val biggestExpense: Transaction? =
        filteredTransactions.filter { it.type == TransactionType.EXPENSE }.maxByOrNull { abs(it.amount) }

    val incomeDeltaPercent: Double? = deltaPercentOf(totalIncome, previousPeriodIncome)

    val expenseDeltaPercent: Double? = deltaPercentOf(totalExpense, previousPeriodExpense)

    val incomeAbsoluteDelta: Double? = absoluteDeltaOf(totalIncome, previousPeriodIncome)

    val expenseAbsoluteDelta: Double? = absoluteDeltaOf(totalExpense, previousPeriodExpense)

    val savingsAmount: Double = totalIncome - abs(totalExpense)

    val savingsRate: Double? = if (totalIncome == 0.0) null else savingsAmount / totalIncome * 100.0

    val incomeTrend: TrendDirection = trendOf(incomeDeltaPercent)

    val expenseTrend: TrendDirection = trendOf(expenseDeltaPercent)

    /** Payment-type balances in enum order, zero entries already removed. */
    val balanceByPaymentTypeOrdered: List<Pair<PaymentType, Double>> =
        PaymentType.entries.mapNotNull { type -> balanceByPaymentType[type]?.let { type to it } }

    companion object {
        val PRESETS = HomeConstant.PRESETS

        fun getDateFromForPreset(index: Int): Long =
            DateRangePreset.dateFromForPreset(index)
    }
}
