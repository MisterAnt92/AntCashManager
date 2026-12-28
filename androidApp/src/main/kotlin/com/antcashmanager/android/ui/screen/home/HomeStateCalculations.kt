package com.antcashmanager.android.ui.screen.home

import com.antcashmanager.android.ui.screen.charts.ChartsConstant.TREND_THRESHOLD_PERCENT
import com.antcashmanager.android.ui.screen.charts.TrendDirection
import kotlin.math.abs

/*
 * Calcoli derivati di [HomeState]: funzioni pure, usate dalle proprietà dello state.
 */

/** Media assoluta per transazione; 0 se non ci sono transazioni. */
internal fun averageAmountOf(
    totalIncome: Double,
    totalExpense: Double,
    transactionCount: Int,
): Double = if (transactionCount > 0) (abs(totalIncome) + abs(totalExpense)) / transactionCount else 0.0

/** Spesa media giornaliera sul periodo selezionato; 0 se il periodo non ha durata positiva. */
internal fun dailyAverageExpenseOf(
    totalExpense: Double,
    dateRangeFrom: Long,
    dateRangeTo: Long,
): Double {
    val days = (dateRangeTo - dateRangeFrom).toDouble() / HomeConstant.ONE_DAY_MS
    return if (days > 0) abs(totalExpense) / days else 0.0
}

/** Variazione percentuale rispetto al periodo precedente; null se il precedente è 0. */
internal fun deltaPercentOf(
    current: Double,
    previous: Double,
): Double? = if (previous == 0.0) null else (current - previous) / abs(previous) * 100.0

/** Variazione assoluta rispetto al periodo precedente; null se il precedente è 0. */
internal fun absoluteDeltaOf(
    current: Double,
    previous: Double,
): Double? = if (previous == 0.0) null else current - previous

/** Direzione del trend dal delta percentuale, con soglia [TREND_THRESHOLD_PERCENT]. */
internal fun trendOf(deltaPercent: Double?): TrendDirection =
    when {
        deltaPercent == null -> TrendDirection.NEUTRAL
        deltaPercent > TREND_THRESHOLD_PERCENT -> TrendDirection.UP
        deltaPercent < -TREND_THRESHOLD_PERCENT -> TrendDirection.DOWN
        else -> TrendDirection.NEUTRAL
    }
