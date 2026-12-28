package com.antcashmanager.android.ui.screen.charts.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.charts.ChartData
import com.antcashmanager.android.ui.screen.charts.MonthlyAmount
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.android.util.LocalCurrencyFormat
import com.antcashmanager.android.util.formatAmount
import com.antcashmanager.android.util.translateWeekday
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
internal fun SpendingForecastCard(
    chartData: ChartData,
    modifier: Modifier = Modifier,
) {
    if (chartData.monthlyData.isEmpty()) return

    val last3Months = chartData.monthlyData.takeLast(3)
    val averageMonthlyExpense =
        if (last3Months.isNotEmpty()) {
            last3Months.map { it.expense }.average()
        } else {
            0.0
        }

    val format = LocalCurrencyFormat.current

    val projectedMonthEnd: Double? = remember(chartData.dailyTimeline) {
        val currentYearMonth = SimpleDateFormat("yyyy-MM", Locale.US).format(Calendar.getInstance().time)
        val currentMonthEntries = chartData.dailyTimeline.filter { it.dateLabel.startsWith(currentYearMonth) }
        val daysElapsed = currentMonthEntries.size
        if (daysElapsed >= 3) {
            val currentMonthSpend = currentMonthEntries.sumOf { it.expense }
            val daysInMonth = Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH)
            currentMonthSpend / daysElapsed * daysInMonth
        } else null
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AppText(
                text = stringResource(id = R.string.chart_spending_forecast_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            VerticalSpacer(SpacingSize.XS)
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                AppText(text = stringResource(id = R.string.chart_avg_monthly))
                AppText(text = formatAmount(averageMonthlyExpense, format))
            }
            if (projectedMonthEnd != null) {
                VerticalSpacer(SpacingSize.XXXS)
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    AppText(text = stringResource(id = R.string.chart_projected_month_end))
                    AppText(text = formatAmount(projectedMonthEnd, format))
                }
            }
        }
    }
}

@Composable
internal fun QuickStatsCard(
    chartData: ChartData,
    modifier: Modifier = Modifier,
) {
    if (chartData.dailyTimeline.isEmpty()) return

    val totalDays = chartData.dailyTimeline.size
    val maxDailyExpense = chartData.dailyTimeline.maxOfOrNull { it.expense } ?: 0.0
    val avgDailyExpense =
        if (totalDays > 0) {
            chartData.dailyTimeline.map { it.expense }.average()
        } else {
            0.0
        }

    val format = LocalCurrencyFormat.current
    val daysTrackedCd = stringResource(R.string.chart_days_tracked_cd, totalDays)
    val maxDailyCd = stringResource(R.string.chart_max_daily_cd, formatAmount(maxDailyExpense, format))
    val avgDailyCd = stringResource(R.string.chart_avg_daily_cd, formatAmount(avgDailyExpense, format))

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AppText(
                text = stringResource(id = R.string.chart_quick_stats_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            VerticalSpacer(SpacingSize.SM)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                // Days Tracked
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                this.contentDescription = daysTrackedCd
                            },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AppText(
                        text = stringResource(id = R.string.chart_days_tracked),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    VerticalSpacer(SpacingSize.XXS)
                    AppText(
                        text = totalDays.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // Max Daily Expense
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                this.contentDescription = maxDailyCd
                            },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AppText(
                        text = stringResource(id = R.string.chart_max_daily),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    VerticalSpacer(SpacingSize.XXS)
                    AppText(
                        text = formatAmount(maxDailyExpense, format),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Average Daily Expense
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                this.contentDescription = avgDailyCd
                            },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AppText(
                        text = stringResource(id = R.string.chart_avg_daily),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    VerticalSpacer(SpacingSize.XXS)
                    AppText(
                        text = formatAmount(avgDailyExpense, format),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun DailyExpenseLineChartCard(
    chartData: ChartData,
    modifier: Modifier = Modifier,
) {
    if (chartData.dailyTimeline.isEmpty()) return

    val displayData = chartData.dailyTimeline.takeLast(14)
    val avgExpense = if (displayData.isNotEmpty()) displayData.map { it.expense }.average() else 0.0
    val format = LocalCurrencyFormat.current

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AppText(
                text = stringResource(id = R.string.chart_daily_expenses_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            VerticalSpacer(SpacingSize.SM)
            ExpenseLineChart(
                dailyExpenses = displayData.map { it.expense },
                modifier = Modifier.fillMaxWidth(),
            )
            VerticalSpacer(SpacingSize.SM)
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                AppText(
                    text = stringResource(id = R.string.chart_last_14_days),
                    style = MaterialTheme.typography.bodySmall,
                )
                AppText(
                    text = "${stringResource(id = R.string.chart_average)}: ${formatAmount(avgExpense, format)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
internal fun WeekdayExpenseCard(
    chartData: ChartData,
    modifier: Modifier = Modifier,
) {
    if (chartData.expenseByWeekday.isEmpty()) return

    val format = LocalCurrencyFormat.current

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AppText(
                text = stringResource(id = R.string.chart_weekday_distribution_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            VerticalSpacer(SpacingSize.SM)
            WeekdayBarChart(
                expenseByWeekday = chartData.expenseByWeekday,
                modifier = Modifier.fillMaxWidth(),
            )
            VerticalSpacer(SpacingSize.SM)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                (1..7).forEach { day ->
                    val expense = chartData.expenseByWeekday[day] ?: 0.0
                    val dayLabel = translateWeekday(day)
                    val amountFormatted = if (expense > 0.0) formatAmount(expense, format) else "—"
                    val weekdayBarCd = stringResource(R.string.chart_weekday_bar_cd, dayLabel, amountFormatted)

                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .semantics(mergeDescendants = true) {
                                    this.contentDescription = weekdayBarCd
                                },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AppText(
                            text = dayLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        VerticalSpacer(SpacingSize.XS)
                        AppText(
                            text = amountFormatted,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (expense > 0.0) FontWeight.Bold else FontWeight.Normal,
                            color = if (expense > 0.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "SpendingForecastCard - Light")
@Composable
private fun SpendingForecastCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SpendingForecastCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "SpendingForecastCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SpendingForecastCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SpendingForecastCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "SpendingForecastCard - 2x", fontScale = 2.0f)
@Composable
private fun SpendingForecastCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SpendingForecastCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "QuickStatsCard - Light")
@Composable
private fun QuickStatsCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        QuickStatsCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "QuickStatsCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun QuickStatsCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        QuickStatsCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "QuickStatsCard - 2x", fontScale = 2.0f)
@Composable
private fun QuickStatsCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        QuickStatsCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "DailyExpenseLineChartCard - Light")
@Composable
private fun DailyExpenseLineChartCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DailyExpenseLineChartCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "DailyExpenseLineChartCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DailyExpenseLineChartCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        DailyExpenseLineChartCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "DailyExpenseLineChartCard - 2x", fontScale = 2.0f)
@Composable
private fun DailyExpenseLineChartCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DailyExpenseLineChartCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "WeekdayExpenseCard - Light")
@Composable
private fun WeekdayExpenseCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        WeekdayExpenseCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "WeekdayExpenseCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WeekdayExpenseCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        WeekdayExpenseCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}

@Preview(showBackground = true, name = "WeekdayExpenseCard - 2x", fontScale = 2.0f)
@Composable
private fun WeekdayExpenseCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        WeekdayExpenseCard(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
            ),
        )
    }
}
