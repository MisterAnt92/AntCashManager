package com.antcashmanager.android.ui.screen.charts.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.screen.charts.ChartData
import com.antcashmanager.android.ui.screen.charts.ChartsConstant
import com.antcashmanager.android.ui.screen.charts.ChartsState
import com.antcashmanager.android.ui.screen.charts.MonthlyAmount
import com.antcashmanager.android.ui.screen.charts.YearlyAmount
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.CurrencyFormat
import com.antcashmanager.domain.usecase.transaction.DateRange
import java.text.SimpleDateFormat
import java.util.Locale

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — charts screen and cards
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "ChartsScreen - Light")
@Composable
private fun ChartsScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsScreen(state = ChartsState(), onEvent = {})
    }
}

@Preview(showBackground = true, name = "ChartsScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChartsScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ChartsScreen(state = ChartsState(), onEvent = {})
    }
}

@Preview(showBackground = true, name = "ChartsScreen - 2x", fontScale = 2.0f)
@Composable
private fun ChartsScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsScreen(state = ChartsState(), onEvent = {})
    }
}

@Preview(showBackground = true, name = "ChartsContent - Light")
@Composable
private fun ChartsContentLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsContent(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
        ),
            dateRange = DateRange(from = 1_700_000_000_000L, to = 1_702_592_000_000L),
            chartsCardOrderRaw = ChartsConstant.DEFAULT_CHARTS_CARDS_ORDER,
            zoomEnabled = true,
        )
    }
}

@Preview(showBackground = true, name = "ChartsContent - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChartsContentDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ChartsContent(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
        ),
            dateRange = DateRange(from = 1_700_000_000_000L, to = 1_702_592_000_000L),
            chartsCardOrderRaw = ChartsConstant.DEFAULT_CHARTS_CARDS_ORDER,
            zoomEnabled = true,
        )
    }
}

@Preview(showBackground = true, name = "ChartsContent - 2x", fontScale = 2.0f)
@Composable
private fun ChartsContentLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsContent(
            chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
        ),
            dateRange = DateRange(from = 1_700_000_000_000L, to = 1_702_592_000_000L),
            chartsCardOrderRaw = ChartsConstant.DEFAULT_CHARTS_CARDS_ORDER,
            zoomEnabled = true,
        )
    }
}

@Preview(showBackground = true, name = "PeriodFilterCard - Light")
@Composable
private fun PeriodFilterCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PeriodFilterCard(
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            selectedPreset = 1,
            dateRange = DateRange(from = 1_700_000_000_000L, to = 1_702_592_000_000L),
            dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.ITALY),
            onPresetSelected = {},
            onShowFromPicker = {},
            onShowToPicker = {},
        )
    }
}

@Preview(showBackground = true, name = "PeriodFilterCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PeriodFilterCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        PeriodFilterCard(
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            selectedPreset = 1,
            dateRange = DateRange(from = 1_700_000_000_000L, to = 1_702_592_000_000L),
            dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.ITALY),
            onPresetSelected = {},
            onShowFromPicker = {},
            onShowToPicker = {},
        )
    }
}

@Preview(showBackground = true, name = "PeriodFilterCard - 2x", fontScale = 2.0f)
@Composable
private fun PeriodFilterCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PeriodFilterCard(
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            selectedPreset = 1,
            dateRange = DateRange(from = 1_700_000_000_000L, to = 1_702_592_000_000L),
            dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.ITALY),
            onPresetSelected = {},
            onShowFromPicker = {},
            onShowToPicker = {},
        )
    }
}

@Preview(showBackground = true, name = "ChartsSummaryRow - Light")
@Composable
private fun ChartsSummaryRowLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsSummaryRow(chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
        ), fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."))
    }
}

@Preview(showBackground = true, name = "ChartsSummaryRow - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChartsSummaryRowDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ChartsSummaryRow(chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
        ), fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."))
    }
}

@Preview(showBackground = true, name = "ChartsSummaryRow - 2x", fontScale = 2.0f)
@Composable
private fun ChartsSummaryRowLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsSummaryRow(chartData = ChartData(
            totalIncome = 2500.0,
            totalExpense = 1800.0,
            expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0, "Svago" to 120.0),
            monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)),
            expenseByWeekday = mapOf(0 to 40.0, 1 to 55.0, 2 to 30.0, 3 to 70.0, 4 to 25.0),
        ), fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."))
    }
}

@Preview(showBackground = true, name = "CategoryPieChartCard - Light")
@Composable
private fun CategoryPieChartCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoryPieChartCard(
            title = "Spese per categoria",
            data = mapOf("Spesa" to 420.0, "Casa" to 310.0),
            translateKeys = false,
            shareSubjectRes = R.string.share_categories_subject,
            chartHeight = 240.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            shareLabel = "Condividi",
            context = LocalContext.current,
            onShared = {},
        )
    }
}

@Preview(showBackground = true, name = "CategoryPieChartCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryPieChartCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        CategoryPieChartCard(
            title = "Spese per categoria",
            data = mapOf("Spesa" to 420.0, "Casa" to 310.0),
            translateKeys = false,
            shareSubjectRes = R.string.share_categories_subject,
            chartHeight = 240.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            shareLabel = "Condividi",
            context = LocalContext.current,
            onShared = {},
        )
    }
}

@Preview(showBackground = true, name = "CategoryPieChartCard - 2x", fontScale = 2.0f)
@Composable
private fun CategoryPieChartCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoryPieChartCard(
            title = "Spese per categoria",
            data = mapOf("Spesa" to 420.0, "Casa" to 310.0),
            translateKeys = false,
            shareSubjectRes = R.string.share_categories_subject,
            chartHeight = 240.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            shareLabel = "Condividi",
            context = LocalContext.current,
            onShared = {},
        )
    }
}

@Preview(showBackground = true, name = "TopCategoriesCard - Light")
@Composable
private fun TopCategoriesCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TopCategoriesCard(
            title = "Top categorie",
            entries = listOf("Spesa" to 420.0, "Casa" to 310.0),
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

@Preview(showBackground = true, name = "TopCategoriesCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TopCategoriesCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TopCategoriesCard(
            title = "Top categorie",
            entries = listOf("Spesa" to 420.0, "Casa" to 310.0),
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

@Preview(showBackground = true, name = "TopCategoriesCard - 2x", fontScale = 2.0f)
@Composable
private fun TopCategoriesCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TopCategoriesCard(
            title = "Top categorie",
            entries = listOf("Spesa" to 420.0, "Casa" to 310.0),
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

@Preview(showBackground = true, name = "MonthlyBarChartCard - Light")
@Composable
private fun MonthlyBarChartCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        MonthlyBarChartCard(
            data = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 1100.0)),
            chartHeight = 180.dp,
            zoomEnabled = true,
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            shareLabel = "Condividi",
            context = LocalContext.current,
            onShared = {},
        )
    }
}

@Preview(showBackground = true, name = "MonthlyBarChartCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MonthlyBarChartCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        MonthlyBarChartCard(
            data = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 1100.0)),
            chartHeight = 180.dp,
            zoomEnabled = true,
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            shareLabel = "Condividi",
            context = LocalContext.current,
            onShared = {},
        )
    }
}

@Preview(showBackground = true, name = "MonthlyBarChartCard - 2x", fontScale = 2.0f)
@Composable
private fun MonthlyBarChartCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        MonthlyBarChartCard(
            data = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 1100.0)),
            chartHeight = 180.dp,
            zoomEnabled = true,
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            shareLabel = "Condividi",
            context = LocalContext.current,
            onShared = {},
        )
    }
}

@Preview(showBackground = true, name = "YearlyBarChartCard - Light")
@Composable
private fun YearlyBarChartCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        YearlyBarChartCard(
            data = listOf(YearlyAmount(2024, "2024", 14000.0, 11000.0), YearlyAmount(2025, "2025", 15000.0, 12500.0)),
            chartHeight = 180.dp,
            zoomEnabled = true,
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            shareLabel = "Condividi",
            context = LocalContext.current,
            onShared = {},
        )
    }
}

@Preview(showBackground = true, name = "YearlyBarChartCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun YearlyBarChartCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        YearlyBarChartCard(
            data = listOf(YearlyAmount(2024, "2024", 14000.0, 11000.0), YearlyAmount(2025, "2025", 15000.0, 12500.0)),
            chartHeight = 180.dp,
            zoomEnabled = true,
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            shareLabel = "Condividi",
            context = LocalContext.current,
            onShared = {},
        )
    }
}

@Preview(showBackground = true, name = "YearlyBarChartCard - 2x", fontScale = 2.0f)
@Composable
private fun YearlyBarChartCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        YearlyBarChartCard(
            data = listOf(YearlyAmount(2024, "2024", 14000.0, 11000.0), YearlyAmount(2025, "2025", 15000.0, 12500.0)),
            chartHeight = 180.dp,
            zoomEnabled = true,
            chartCardContainerColor = MaterialTheme.colorScheme.surface,
            fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
            shareLabel = "Condividi",
            context = LocalContext.current,
            onShared = {},
        )
    }
}

@Preview(showBackground = true, name = "SummaryCard - Light")
@Composable
private fun SummaryCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SummaryCard(
            state = SummaryCardState(
                label = "Entrate",
                amount = 2500.0,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
                isBalance = false,
                includesIncome = true,
            ),
        )
    }
}

@Preview(showBackground = true, name = "SummaryCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SummaryCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SummaryCard(
            state = SummaryCardState(
                label = "Entrate",
                amount = 2500.0,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
                isBalance = false,
                includesIncome = true,
            ),
        )
    }
}

@Preview(showBackground = true, name = "SummaryCard - 2x", fontScale = 2.0f)
@Composable
private fun SummaryCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SummaryCard(
            state = SummaryCardState(
                label = "Entrate",
                amount = 2500.0,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."),
                isBalance = false,
                includesIncome = true,
            ),
        )
    }
}
