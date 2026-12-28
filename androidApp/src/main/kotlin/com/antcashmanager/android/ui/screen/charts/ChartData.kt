package com.antcashmanager.android.ui.screen.charts

import com.antcashmanager.android.ui.screen.charts.ChartsConstant.TREND_THRESHOLD_PERCENT
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.model.sumAmountsByPaymentMethod
import kotlin.math.abs

enum class TrendDirection(val symbol: String) {
    UP("↑"),
    DOWN("↓"),
    NEUTRAL("→"),
}

internal fun trendOf(delta: Double?) = when {
    delta == null                    -> TrendDirection.NEUTRAL
    delta > TREND_THRESHOLD_PERCENT  -> TrendDirection.UP
    delta < -TREND_THRESHOLD_PERCENT -> TrendDirection.DOWN
    else                             -> TrendDirection.NEUTRAL
}

/**
 * Dettagli di un singolo gruppo (categoria o metodo di pagamento) per il bottom sheet.
 * [previousTotal] è il totale assoluto del periodo precedente, usato per il trend.
 */
data class ChartGroupStats(
    val count: Int = 0,
    val previousTotal: Double = 0.0,
    val largest: TransactionSummary? = null,
    val recent: List<TransactionSummary> = emptyList(),
) {
    /** Variazione percentuale di [currentTotal] rispetto al periodo precedente. */
    fun deltaPercentAgainst(currentTotal: Double): Double? =
        if (previousTotal == 0.0) null
        else (abs(currentTotal) - previousTotal) / previousTotal * 100.0
}

/**
 * Stato aggregato per i grafici.
 */
data class ChartData(
    val incomeByCategory: Map<String, Double> = emptyMap(),
    val expenseByCategory: Map<String, Double> = emptyMap(),
    val incomeCountByCategory: Map<String, Int> = emptyMap(),
    val expenseCountByCategory: Map<String, Int> = emptyMap(),
    val incomeGroups: Map<String, ChartGroupStats> = emptyMap(),
    val expenseGroups: Map<String, ChartGroupStats> = emptyMap(),
    val paymentGroups: Map<PaymentType, ChartGroupStats> = emptyMap(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val monthlyData: List<MonthlyAmount> = emptyList(),
    val yearlyData: List<YearlyAmount> = emptyList(),
    val paymentTypeBreakdown: Map<PaymentType, Double> = emptyMap(),
    val dailyTimeline: List<DailyAmount> = emptyList(),
    val expenseByWeekday: Map<Int, Double> = emptyMap(),
    val previousPeriodIncome: Double = 0.0,
    val previousPeriodExpense: Double = 0.0,
) {
    val incomeDeltaPercent: Double?
        get() = if (previousPeriodIncome == 0.0) null
                else (totalIncome - previousPeriodIncome) / abs(previousPeriodIncome) * 100.0

    val expenseDeltaPercent: Double?
        get() = if (previousPeriodExpense == 0.0) null
                else (totalExpense - previousPeriodExpense) / abs(previousPeriodExpense) * 100.0

    val incomeTrend: TrendDirection get() = trendOf(incomeDeltaPercent)
    val expenseTrend: TrendDirection get() = trendOf(expenseDeltaPercent)
}

data class MonthlyAmount(
    val label: String,
    val income: Double,
    val expense: Double,
)

data class YearlyAmount(
    val year: Int,
    val label: String,
    val income: Double,
    val expense: Double,
)

data class DailyAmount(
    val dateLabel: String,
    val expense: Double,
)

private const val RECENT_TRANSACTIONS_LIMIT = 5

/**
 * Calcola i dettagli per ogni categoria di entrata/uscita e per ogni metodo di pagamento
 * usando il periodo corrente e quello precedente (per il trend).
 */
internal fun buildChartGroups(
    current: List<Transaction>,
    previous: List<Transaction>,
): Triple<Map<String, ChartGroupStats>, Map<String, ChartGroupStats>, Map<PaymentType, ChartGroupStats>> {
    fun byCategory(type: TransactionType): Map<String, ChartGroupStats> {
        val prevByCategory = previous.filter { it.type == type }.groupBy { it.category }
        return current
            .filter { it.type == type }
            .groupBy { it.category }
            .mapValues { (category, txs) ->
                statsOf(txs, prevByCategory[category].orEmpty().sumOf { abs(it.amount) })
            }
    }

    val previousNetByPayment = previous.sumAmountsByPaymentMethod()
    val payment =
        current
            .groupBy { it.paymentType }
            .mapValues { (type, txs) ->
                statsOf(txs, abs(previousNetByPayment[type] ?: 0.0))
            }

    return Triple(byCategory(TransactionType.INCOME), byCategory(TransactionType.EXPENSE), payment)
}

private fun statsOf(txs: List<Transaction>, previousTotal: Double): ChartGroupStats {
    val summaries = txs.sortedByDescending { it.timestamp }.map { it.toSummary() }
    return ChartGroupStats(
        count = txs.size,
        previousTotal = previousTotal,
        largest = summaries.maxByOrNull { abs(it.amount) },
        recent = summaries.take(RECENT_TRANSACTIONS_LIMIT),
    )
}
