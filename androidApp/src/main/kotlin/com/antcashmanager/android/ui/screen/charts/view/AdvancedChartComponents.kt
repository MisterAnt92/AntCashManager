package com.antcashmanager.android.ui.screen.charts.view

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

const val padding = 32f

/**
 * Line chart with points showing daily expense trends.
 * Uses simplified rendering for better performance.
 */
@Composable
internal fun ExpenseLineChart(
    dailyExpenses: List<Double>,
    modifier: Modifier = Modifier,
) {
    if (dailyExpenses.isEmpty()) {
        return
    }

    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.error
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)

    Box(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(150.dp),
        ) {
            val padding = 32f
            val chartWidth = size.width - (padding * 2)
            val chartHeight = size.height - (padding * 2)

            if (chartWidth <= 0 || chartHeight <= 0) return@Canvas

            // Find max value for scaling
            val maxValue = dailyExpenses.maxOrNull() ?: 1.0
            if (maxValue <= 0.0) return@Canvas

            val pointSpacing = chartWidth / (dailyExpenses.size - 1).coerceAtLeast(1)

            // Draw grid lines
            repeat(4) { i ->
                val y = padding + (chartHeight / 3f) * i
                drawLine(
                    color = gridColor.copy(alpha = 0.2f),
                    start = Offset(padding, y),
                    end = Offset(size.width - padding, y),
                    strokeWidth = 1f,
                )
            }

            // Draw line and points
            val points = mutableListOf<Offset>()
            dailyExpenses.forEachIndexed { index, value ->
                val x = padding + (index * pointSpacing)
                val normalizedValue = (value / maxValue).coerceIn(0.0, 1.0).toFloat()
                val y = size.height - padding - (normalizedValue * chartHeight)
                points.add(Offset(x, y))
            }

            // Draw line connecting points
            for (i in 0 until points.size - 1) {
                drawLine(
                    color = lineColor,
                    start = points[i],
                    end = points[i + 1],
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round,
                )
            }

            // Draw points
            points.forEach { point ->
                drawCircle(
                    color = pointColor,
                    radius = 4.5f,
                    center = point,
                )
                drawCircle(
                    color = pointColor.copy(alpha = 0.3f),
                    radius = 8f,
                    center = point,
                )
            }
        }
    }
}

/**
 * Bar chart showing average expense distribution across days of week (1=Mon...7=Sun).
 * Simplified rendering for performance and type safety.
 */
@Composable
internal fun WeekdayBarChart(
    expenseByWeekday: Map<Int, Double>,
    modifier: Modifier = Modifier,
) {
    if (expenseByWeekday.isEmpty()) {
        return
    }

    val barColor = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)

    Box(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(140.dp),
        ) {
            val padding = 32f
            val chartWidth = size.width - (padding * 2)
            val chartHeight = size.height - (padding * 2)

            if (chartWidth <= 0 || chartHeight <= 0) return@Canvas

            // Find max value for scaling
            val maxValue = expenseByWeekday.values.maxOrNull() ?: 1.0
            if (maxValue <= 0.0) return@Canvas

            val barWidth = chartWidth / 7f * 0.7f
            val barSpacing = chartWidth / 7f

            // Draw grid lines
            repeat(4) { i ->
                val y = padding + (chartHeight / 3f) * i
                drawLine(
                    color = gridColor.copy(alpha = 0.2f),
                    start = Offset(padding, y),
                    end = Offset(size.width - padding, y),
                    strokeWidth = 1f,
                )
            }

            // Draw bars for each day (1-7)
            (1..7).forEach { day ->
                val expense = expenseByWeekday[day] ?: 0.0
                if (expense > 0.0) {
                    val normalizedHeight = (expense / maxValue).coerceIn(0.0, 1.0).toFloat()
                    val x = padding + (day - 1) * barSpacing + (barSpacing - barWidth) / 2f
                    val barHeight = normalizedHeight * chartHeight
                    val y = size.height - padding - barHeight

                    // Determine color based on expense level
                    val color =
                        when {
                            expense > maxValue * 0.7 -> errorColor
                            expense > maxValue * 0.4 -> tertiaryColor
                            else -> barColor
                        }

                    // Draw bar
                    drawRect(
                        color = color,
                        topLeft = Offset(x, y),
                        size =
                            androidx.compose.ui.geometry
                                .Size(barWidth, barHeight),
                    )

                    // Highlight for better visibility
                    drawRect(
                        color = Color.White.copy(alpha = 0.2f),
                        topLeft = Offset(x, y),
                        size =
                            androidx.compose.ui.geometry
                                .Size(barWidth * 0.3f, barHeight),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "ExpenseLineChart - Light")
@Composable
private fun ExpenseLineChartLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ExpenseLineChart(
            dailyExpenses = listOf(12.5, 40.0, 18.0, 75.0, 22.0, 9.0, 33.0),
            modifier = Modifier.size(width = 320.dp, height = 160.dp),
        )
    }
}

@Preview(showBackground = true, name = "ExpenseLineChart - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExpenseLineChartDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ExpenseLineChart(
            dailyExpenses = listOf(12.5, 40.0, 18.0, 75.0, 22.0, 9.0, 33.0),
            modifier = Modifier.size(width = 320.dp, height = 160.dp),
        )
    }
}

@Preview(showBackground = true, name = "ExpenseLineChart - 2x", fontScale = 2.0f)
@Composable
private fun ExpenseLineChartLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ExpenseLineChart(
            dailyExpenses = listOf(12.5, 40.0, 18.0, 75.0, 22.0, 9.0, 33.0),
            modifier = Modifier.size(width = 320.dp, height = 160.dp),
        )
    }
}

@Preview(showBackground = true, name = "WeekdayBarChart - Light")
@Composable
private fun WeekdayBarChartLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        WeekdayBarChart(
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0, 5 to 90.0, 6 to 60.0),
            modifier = Modifier.size(width = 320.dp, height = 160.dp),
        )
    }
}

@Preview(showBackground = true, name = "WeekdayBarChart - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WeekdayBarChartDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        WeekdayBarChart(
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0, 5 to 90.0, 6 to 60.0),
            modifier = Modifier.size(width = 320.dp, height = 160.dp),
        )
    }
}

@Preview(showBackground = true, name = "WeekdayBarChart - 2x", fontScale = 2.0f)
@Composable
private fun WeekdayBarChartLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        WeekdayBarChart(
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0, 5 to 90.0, 6 to 60.0),
            modifier = Modifier.size(width = 320.dp, height = 160.dp),
        )
    }
}
