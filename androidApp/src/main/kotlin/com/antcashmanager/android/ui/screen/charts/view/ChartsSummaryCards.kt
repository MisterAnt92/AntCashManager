package com.antcashmanager.android.ui.screen.charts.view

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.compose.theme.ExpenseRed
import com.antcashmanager.compose.theme.IncomeGreen
import com.antcashmanager.architecture.ErrorState
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.antcashmanager.android.ui.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.touchlab.kermit.Logger
import com.antcashmanager.android.R
import com.antcashmanager.android.data.formatter.ShareTextFormatter
import com.antcashmanager.android.navigation.LocalScreenHeaderConfigCallback
import com.antcashmanager.android.navigation.ScreenHeaderConfig
import com.antcashmanager.android.ui.base.LocalMultiPaneCoordinator
import com.antcashmanager.compose.layout.LocalDisplayFeatures
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.layout.rememberAdaptiveLayoutInfo
import com.antcashmanager.compose.feedback.AntEmptyState
import com.antcashmanager.compose.feedback.AntErrorState
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.android.ui.screen.charts.ChartData
import com.antcashmanager.android.ui.screen.charts.ChartDetailsData
import com.antcashmanager.android.ui.screen.charts.ChartEvent
import com.antcashmanager.android.ui.screen.charts.ChartsConstant
import com.antcashmanager.android.ui.screen.charts.ChartsViewModel
import com.antcashmanager.android.ui.screen.charts.MonthlyAmount
import com.antcashmanager.android.ui.screen.charts.YearlyAmount
import com.antcashmanager.android.ui.theme.ThemeConstants
import com.antcashmanager.compose.locals.LocalAmountsMasked
import com.antcashmanager.compose.locals.LocalCurrencyFormat
import com.antcashmanager.android.util.PROTECTED_INCOME_CATEGORY
import com.antcashmanager.android.util.formatAmount
import com.antcashmanager.android.util.maskDigits
import com.antcashmanager.android.util.translateCategory
import com.antcashmanager.android.util.translateCategoryPlain
import com.antcashmanager.domain.model.CurrencyFormat
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.usecase.transaction.DateRange
import kotlinx.coroutines.flow.map
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import com.antcashmanager.compose.layout.AdaptiveLayoutInfo
import com.antcashmanager.compose.surfaces.EqualHeightRow
import com.antcashmanager.compose.surfaces.equalHeightCell
import com.antcashmanager.android.ui.screen.charts.model.ChartCardType
import com.antcashmanager.android.ui.screen.common.DateRangePreset
import com.antcashmanager.android.ui.screen.charts.ChartsState

@Composable
internal fun PeriodFilterCard(
    chartCardContainerColor: Color,
    selectedPreset: Int,
    dateRange: DateRange,
    dateFormat: SimpleDateFormat,
    onPresetSelected: (Int) -> Unit,
    onShowFromPicker: () -> Unit,
    onShowToPicker: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = chartCardContainerColor,
            ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AppText(
                text = stringResource(R.string.charts_period),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            VerticalSpacer(SpacingSize.XS)
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DateRangePreset.PRESETS.forEachIndexed { index, (labelRes, _) ->
                    FilterChip(
                        selected = selectedPreset == index,
                        onClick = { onPresetSelected(index) },
                        label = {
                            AppText(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                            )
                        },
                        shape = RoundedCornerShape(50),
                    )
                }
            }
            VerticalSpacer(SpacingSize.XS)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppText(
                    text =
                        stringResource(
                            R.string.charts_from,
                            dateFormat.format(Date(dateRange.from)),
                        ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onShowFromPicker,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = stringResource(R.string.charts_pick_start_date),
                        modifier = Modifier.size(20.dp),
                    )
                }
                AppText(
                    text =
                        stringResource(
                            R.string.charts_to,
                            dateFormat.format(Date(dateRange.to)),
                        ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onShowToPicker,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = stringResource(R.string.charts_pick_end_date),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ChartsSummaryRow(
    chartData: ChartData,
    fmt: CurrencyFormat,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val balance = chartData.totalIncome - chartData.totalExpense

        SummaryCard(
            modifier = Modifier.weight(1f),
            state =
                SummaryCardState(
                    label = stringResource(R.string.charts_income),
                    amount = chartData.totalIncome,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    fmt = fmt,
                    includesIncome = true,
                ),
        )
        SummaryCard(
            modifier = Modifier.weight(1f),
            state =
                SummaryCardState(
                    label = stringResource(R.string.charts_expenses),
                    amount = chartData.totalExpense,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    fmt = fmt,
                    includesIncome = false,
                ),
        )
        SummaryCard(
            modifier = Modifier.weight(1f),
            state =
                SummaryCardState(
                    label = stringResource(R.string.share_balance),
                    amount = balance,
                    containerColor =
                        if (balance >= 0) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                    contentColor =
                        if (balance >= 0) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        },
                    fmt = fmt,
                    isBalance = true,
                    includesIncome = true,
                ),
        )
    }
}

/**
 * Card generica per un grafico a torta (entrate/uscite per categoria o ripartizione per
 * metodo di pagamento). [translateKeys] applica [translateCategory] alle chiavi di [data]
 * (necessario solo per le categorie, non per le etichette già localizzate del metodo di
 * pagamento).
 *
 * Supporta tap-to-details interaction tramite onCategorySelected callback.
 */

@Composable
internal fun CategoryPieChartCard(
    modifier: Modifier = Modifier,
    title: String,
    data: Map<String, Double>,
    translateKeys: Boolean,
    @StringRes shareSubjectRes: Int,
    chartHeight: Dp,
    zoomEnabled: Boolean,
    chartCardContainerColor: Color,
    fmt: CurrencyFormat,
    shareLabel: String,
    context: Context,
    onShared: () -> Unit,
    onCategorySelected: (String, Double, Long) -> Unit = { _, _, _ -> },
    maskMode: AmountMaskMode = AmountMaskMode.NONE,
) {
    val shareSubject = stringResource(shareSubjectRes)
    // L'aggregato totale del breakdown resta mascherato in blocco se può contenere entrate
    // (PROTECT_SALARY/ALL), anche se le singole voci non-stipendio sotto sono mostrate in chiaro.
    val masked = LocalAmountsMasked.current && maskMode != AmountMaskMode.NONE
    val displayData =
        if (translateKeys) {
            data.entries.associate { (key, value) -> translateCategory(key) to value }
        } else {
            data
        }
    val protectedCategoryLabel =
        if (translateKeys) translateCategory(PROTECTED_INCOME_CATEGORY) else PROTECTED_INCOME_CATEGORY
    val chartSummaryDescription =
        stringResource(
            R.string.charts_chart_summary_cd,
            title,
            displayData.size,
            formatAmount(
                displayData.values.sumOf { abs(it) },
                fmt,
            ).let { if (masked) maskDigits(it) else it },
        )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = chartCardContainerColor,
            ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppText(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                IconButton(
                    onClick = {
                        val shareText =
                            ShareTextFormatter.buildCategoryShareText(
                                context = context,
                                data = displayData,
                                fmt = fmt,
                            )
                        val intent =
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, shareSubject)
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                        onShared()
                        context.startActivity(Intent.createChooser(intent, shareLabel))
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = shareLabel,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            VerticalSpacer(SpacingSize.SM)

            // Interactive pie chart with tap-to-details
            InteractivePieChart(
                data = displayData,
                onCategorySelected = { category, amount, colorHex ->
                    // Map translated category back to original if needed
                    val originalCategory =
                        if (translateKeys) {
                            data.entries
                                .find {
                                    translateCategoryPlain(context, it.key) == category
                                }?.key ?: category
                        } else {
                            category
                        }
                    onCategorySelected(originalCategory, amount, colorHex)
                },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(chartHeight)
                        .semantics { contentDescription = chartSummaryDescription },
            )

            VerticalSpacer(SpacingSize.SM)
            PieLegend(
                data = displayData,
                maskMode = maskMode,
                protectedCategoryLabel = protectedCategoryLabel,
            )
        }
    }
}

/**
 * Lista compatta delle categorie principali (per importo assoluto) di entrate o uscite.
 * Utile scorciatoia visiva accanto ai grafici a torta, soprattutto su schermi piccoli
 * dove le fette della torta sono meno leggibili.
 */

@Composable
internal fun TopCategoriesCard(
    modifier: Modifier = Modifier,
    title: String,
    entries: List<Pair<String, Double>>,
    fmt: CurrencyFormat,
    chartCardContainerColor: Color,
    maskMode: AmountMaskMode = AmountMaskMode.NONE,
) {
    val total = entries.sumOf { abs(it.second) }
    val maskEnabled = LocalAmountsMasked.current
    Card(
        modifier = modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = chartCardContainerColor,
            ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AppText(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            VerticalSpacer(SpacingSize.SM)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                entries.forEachIndexed { index, (category, amount) ->
                    val categoryLabel = translateCategory(category)
                    val percent = if (total > 0) (abs(amount) / total) * 100 else 0.0
                    val percentText = "%.0f".format(percent)
                    val masked =
                        maskEnabled &&
                            when (maskMode) {
                                AmountMaskMode.NONE -> false
                                AmountMaskMode.PROTECT_SALARY -> category == PROTECTED_INCOME_CATEGORY
                                AmountMaskMode.ALL -> true
                            }
                    val itemDescription =
                        stringResource(
                            R.string.charts_category_item_cd,
                            categoryLabel,
                            formatAmount(abs(amount), fmt).let { if (masked) maskDigits(it) else it },
                            percentText,
                        )
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) {
                                    contentDescription = itemDescription
                                },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(24.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        CircleShape,
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppText(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        AppText(
                            text = categoryLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        AppText(
                            text =
                                formatAmount(
                                    abs(amount),
                                    fmt,
                                ).let { if (masked) maskDigits(it) else it },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MonthlyBarChartCard(
    modifier: Modifier = Modifier,
    data: List<MonthlyAmount>,
    chartHeight: Dp,
    zoomEnabled: Boolean,
    chartCardContainerColor: Color,
    fmt: CurrencyFormat,
    shareLabel: String,
    context: Context,
    onShared: () -> Unit,
) {
    val monthlyShareSubject = stringResource(R.string.share_monthly_subject)
    val title = stringResource(R.string.charts_monthly_overview)
    val masked = LocalAmountsMasked.current
    val chartSummaryDescription =
        stringResource(
            R.string.charts_chart_summary_cd,
            title,
            data.size,
            formatAmount(
                data.sumOf { it.income - it.expense },
                fmt,
            ).let { if (masked) maskDigits(it) else it },
        )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = chartCardContainerColor,
            ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppText(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                IconButton(
                    onClick = {
                        val shareText =
                            ShareTextFormatter.buildMonthlyShareText(
                                context = context,
                                data = data,
                                fmt = fmt,
                            )
                        val intent =
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, monthlyShareSubject)
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                        onShared()
                        context.startActivity(Intent.createChooser(intent, shareLabel))
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = shareLabel,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            VerticalSpacer(SpacingSize.SM)

            // Legend at top
            BarChartLegend()

            VerticalSpacer(SpacingSize.XS)

            // Scrollable bar chart for many months
            val chartWidth = (data.size * 80).coerceAtLeast(300)
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
            ) {
                ZoomableBarChart(
                    data = data,
                    zoomEnabled = zoomEnabled,
                    modifier =
                        Modifier
                            .width(chartWidth.dp)
                            .height(chartHeight)
                            .semantics { contentDescription = chartSummaryDescription },
                )
            }

            VerticalSpacer(SpacingSize.XS)
        }
    }
}

@Composable
internal fun YearlyBarChartCard(
    modifier: Modifier = Modifier,
    data: List<YearlyAmount>,
    chartHeight: Dp,
    zoomEnabled: Boolean,
    chartCardContainerColor: Color,
    fmt: CurrencyFormat,
    shareLabel: String,
    context: Context,
    onShared: () -> Unit,
) {
    val yearlyShareSubject = stringResource(R.string.share_yearly_subject)
    val title = stringResource(R.string.charts_yearly_overview)
    val masked = LocalAmountsMasked.current
    val chartSummaryDescription =
        stringResource(
            R.string.charts_chart_summary_cd,
            title,
            data.size,
            formatAmount(
                data.sumOf { it.income - it.expense },
                fmt,
            ).let { if (masked) maskDigits(it) else it },
        )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = chartCardContainerColor,
            ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppText(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                IconButton(
                    onClick = {
                        val shareText =
                            ShareTextFormatter.buildYearlyShareText(
                                context = context,
                                data = data,
                                fmt = fmt,
                            )
                        val intent =
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, yearlyShareSubject)
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                        onShared()
                        context.startActivity(Intent.createChooser(intent, shareLabel))
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = shareLabel,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            VerticalSpacer(SpacingSize.SM)

            // Legend at top
            BarChartLegend()

            VerticalSpacer(SpacingSize.XS)

            // Scrollable bar chart for years
            val yearlyChartWidth = (data.size * 100).coerceAtLeast(300)
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
            ) {
                ZoomableYearlyBarChart(
                    data = data,
                    zoomEnabled = zoomEnabled,
                    modifier =
                        Modifier
                            .width(yearlyChartWidth.dp)
                            .height(chartHeight)
                            .semantics { contentDescription = chartSummaryDescription },
                )
            }

            VerticalSpacer(SpacingSize.XS)
        }
    }
}

@Composable
internal fun SummaryCard(
    state: SummaryCardState,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = state.containerColor),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AppText(
                text = state.label,
                style = MaterialTheme.typography.labelSmall,
                color = state.contentColor.copy(alpha = ThemeConstants.HIGH_EMPHASIS_TEXT_ALPHA),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
            VerticalSpacer(SpacingSize.XXXS)
            AppText(
                text =
                    formatAmount(abs(state.amount), state.fmt)
                        .let { if (LocalAmountsMasked.current && state.includesIncome) maskDigits(it) else it },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = state.contentColor,
                maxLines = 1,
            )
            if (state.isBalance) {
                Box(
                    modifier =
                        Modifier
                            .padding(top = 4.dp)
                            .size(6.dp)
                            .background(
                                if (state.amount >= 0) IncomeGreen else ExpenseRed,
                                CircleShape,
                            ),
                )
            } else {
                // Spacer to maintain same height across all cards
                VerticalSpacer(SpacingSize.SM)
            }
        }
    }
}

private val previewDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
private val previewFmt = CurrencyFormat.DEFAULT
private val previewChartData =
    ChartData(
        totalIncome = 2500.0,
        totalExpense = 1800.0,
        expenseByCategory = mapOf("Food" to 600.0, "Transport" to 200.0, "Rent" to 1000.0),
    )
private val previewMonthlyData =
    listOf(
        MonthlyAmount("Gen", income = 2500.0, expense = 1800.0),
        MonthlyAmount("Feb", income = 2600.0, expense = 1700.0),
        MonthlyAmount("Mar", income = 2400.0, expense = 1900.0),
    )
private val previewYearlyData =
    listOf(
        YearlyAmount(2024, "2024", income = 30000.0, expense = 22000.0),
        YearlyAmount(2025, "2025", income = 31000.0, expense = 21500.0),
    )

@Preview(showBackground = true, name = "PeriodFilterCard - Light")
@Composable
private fun PeriodFilterCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PeriodFilterCard(
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            selectedPreset = 1,
            dateRange = DateRange(0L, System.currentTimeMillis()),
            dateFormat = previewDateFormat,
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
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            selectedPreset = 1,
            dateRange = DateRange(0L, System.currentTimeMillis()),
            dateFormat = previewDateFormat,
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
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            selectedPreset = 1,
            dateRange = DateRange(0L, System.currentTimeMillis()),
            dateFormat = previewDateFormat,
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
        ChartsSummaryRow(chartData = previewChartData, fmt = previewFmt)
    }
}

@Preview(showBackground = true, name = "ChartsSummaryRow - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChartsSummaryRowDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ChartsSummaryRow(chartData = previewChartData, fmt = previewFmt)
    }
}

@Preview(showBackground = true, name = "ChartsSummaryRow - 2x", fontScale = 2.0f)
@Composable
private fun ChartsSummaryRowLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsSummaryRow(chartData = previewChartData, fmt = previewFmt)
    }
}

@Preview(showBackground = true, name = "CategoryPieChartCard - Light")
@Composable
private fun CategoryPieChartCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoryPieChartCard(
            title = "Spese per categoria",
            data = mapOf("Food" to 600.0, "Transport" to 200.0, "Rent" to 1000.0),
            translateKeys = false,
            shareSubjectRes = R.string.share_monthly_subject,
            chartHeight = 220.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            fmt = previewFmt,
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
            data = mapOf("Food" to 600.0, "Transport" to 200.0, "Rent" to 1000.0),
            translateKeys = false,
            shareSubjectRes = R.string.share_monthly_subject,
            chartHeight = 220.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            fmt = previewFmt,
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
            data = mapOf("Food" to 600.0, "Transport" to 200.0, "Rent" to 1000.0),
            translateKeys = false,
            shareSubjectRes = R.string.share_monthly_subject,
            chartHeight = 220.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            fmt = previewFmt,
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
            entries = listOf("Rent" to 1000.0, "Food" to 600.0, "Transport" to 200.0),
            fmt = previewFmt,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Preview(showBackground = true, name = "TopCategoriesCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TopCategoriesCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TopCategoriesCard(
            title = "Top categorie",
            entries = listOf("Rent" to 1000.0, "Food" to 600.0, "Transport" to 200.0),
            fmt = previewFmt,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Preview(showBackground = true, name = "TopCategoriesCard - 2x", fontScale = 2.0f)
@Composable
private fun TopCategoriesCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TopCategoriesCard(
            title = "Top categorie",
            entries = listOf("Rent" to 1000.0, "Food" to 600.0, "Transport" to 200.0),
            fmt = previewFmt,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Preview(showBackground = true, name = "MonthlyBarChartCard - Light")
@Composable
private fun MonthlyBarChartCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        MonthlyBarChartCard(
            data = previewMonthlyData,
            chartHeight = 220.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            fmt = previewFmt,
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
            data = previewMonthlyData,
            chartHeight = 220.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            fmt = previewFmt,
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
            data = previewMonthlyData,
            chartHeight = 220.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            fmt = previewFmt,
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
            data = previewYearlyData,
            chartHeight = 220.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            fmt = previewFmt,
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
            data = previewYearlyData,
            chartHeight = 220.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            fmt = previewFmt,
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
            data = previewYearlyData,
            chartHeight = 220.dp,
            zoomEnabled = false,
            chartCardContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            fmt = previewFmt,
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
            state =
                SummaryCardState(
                    label = "Saldo",
                    amount = 700.0,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    fmt = previewFmt,
                    isBalance = true,
                ),
        )
    }
}

@Preview(showBackground = true, name = "SummaryCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SummaryCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SummaryCard(
            state =
                SummaryCardState(
                    label = "Saldo",
                    amount = 700.0,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    fmt = previewFmt,
                    isBalance = true,
                ),
        )
    }
}

@Preview(showBackground = true, name = "SummaryCard - 2x", fontScale = 2.0f)
@Composable
private fun SummaryCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SummaryCard(
            state =
                SummaryCardState(
                    label = "Saldo",
                    amount = 700.0,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    fmt = previewFmt,
                    isBalance = true,
                ),
        )
    }
}
