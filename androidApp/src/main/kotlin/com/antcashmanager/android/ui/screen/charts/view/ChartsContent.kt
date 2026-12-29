package com.antcashmanager.android.ui.screen.charts.view

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview
import com.antcashmanager.compose.theme.AntCashManagerTheme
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChartsContent(
    chartData: ChartData,
    dateRange: DateRange,
    initialPresetIndex: Int = 1,
    zoomEnabled: Boolean = false,
    chartsCardOrderRaw: String,
    errorState: ErrorState = ErrorState(),
    isLoading: Boolean = false,
    selectedChartDetails: ChartDetailsData? = null,
    onDateRangeChanged: (Long, Long) -> Unit = { _, _ -> },
    onPresetSelected: (Int) -> Unit = {},
    onEvent: (ChartEvent) -> Unit = {},
) {
    // Computed before the early return so the skeleton matches the real grid layout
    val skeletonAdaptive = rememberAdaptiveLayoutInfo(displayFeatures = LocalDisplayFeatures.current)
    if (isLoading) {
        ChartsSkeletonLoader(isExpanded = skeletonAdaptive.isExpanded && !skeletonAdaptive.hasFold)
        return
    }

    // Error state overlay (FASE 5: Error Feedback UX)
    if (errorState.isError) {
        AntErrorState(
            mascotRes = R.drawable.ic_piggy_bank,
            title = errorState.message ?: stringResource(R.string.error_generic),
            subtitle = stringResource(R.string.error_generic_subtitle),
            modifier = Modifier.fillMaxSize(),
            retryLabel = null,
            onRetry = null,
        )
        return
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Foldable device support
    val displayFeatures = LocalDisplayFeatures.current
    val adaptiveLayoutInfo = rememberAdaptiveLayoutInfo(displayFeatures = displayFeatures)
    val multiPaneCoordinator = LocalMultiPaneCoordinator.current
    val foldingFeature = adaptiveLayoutInfo.foldingFeature
    val isGridLayout = adaptiveLayoutInfo.isExpanded && !adaptiveLayoutInfo.hasFold

    val appLocale = LocalLocale.current
    val dateFormat = remember(appLocale) { SimpleDateFormat("dd MMM yyyy", appLocale) }
    val fmt = LocalCurrencyFormat.current
    val shareLabel = stringResource(R.string.share)
    var selectedPreset by remember { mutableIntStateOf(initialPresetIndex) }
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }
    var isVisualizationsSectionExpanded by remember { mutableStateOf(true) }

    // Charts card ordering state - persists across session and restores from settings
    var localChartsCardOrderRaw by remember(chartsCardOrderRaw) {
        mutableStateOf(chartsCardOrderRaw)
    }
    val chartsCardOrder =
        remember(localChartsCardOrderRaw) {
            ChartCardType
                .parse(localChartsCardOrderRaw)
        }
    var showChartsCardsOrderDialog by remember { mutableStateOf(false) }

    val chartCardContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh

    // Handle back press when details sheet is open
    BackHandler(enabled = selectedChartDetails != null) {
        onEvent(ChartEvent.ClearChartSelectionEvent)
    }

    // Sync selectedPreset when initialPresetIndex changes
    LaunchedEffect(initialPresetIndex) {
        selectedPreset = initialPresetIndex
    }

    // Track chart loading completion
    LaunchedEffect(chartData) {
        if (chartData.incomeByCategory.isNotEmpty() || chartData.expenseByCategory.isNotEmpty()) {
            val totalDataPoints =
                (
                    chartData.incomeByCategory.size + chartData.expenseByCategory.size +
                        chartData.monthlyData.size + chartData.yearlyData.size
                    )
            onEvent(ChartEvent.LogChartLoadingCompletedEvent(totalDataPoints))
        }
    }

    // Configure screen header with actions
    val headerConfigCallback = LocalScreenHeaderConfigCallback.current
    val chartsTitle = stringResource(R.string.common_charts)
    LaunchedEffect(Unit) {
        headerConfigCallback?.invoke(
            ScreenHeaderConfig(
                title = chartsTitle,
                hasOrderOption = true,
                onOrderClick = { showChartsCardsOrderDialog = true },
            ),
        )
    }

    // Charts cards order dialog
    if (showChartsCardsOrderDialog) {
        ChartsCardsOrderDialog(
            order = chartsCardOrder,
            onMoveUp = { index ->
                if (index > 0) {
                    val mutableOrder = chartsCardOrder.toMutableList()
                    val temp = mutableOrder[index]
                    mutableOrder[index] = mutableOrder[index - 1]
                    mutableOrder[index - 1] = temp
                    localChartsCardOrderRaw =
                        ChartCardType
                            .serialize(mutableOrder)
                }
            },
            onMoveDown = { index ->
                if (index < chartsCardOrder.size - 1) {
                    val mutableOrder = chartsCardOrder.toMutableList()
                    val temp = mutableOrder[index]
                    mutableOrder[index] = mutableOrder[index + 1]
                    mutableOrder[index + 1] = temp
                    localChartsCardOrderRaw =
                        ChartCardType
                            .serialize(mutableOrder)
                }
            },
            onDismiss = { showChartsCardsOrderDialog = false },
            onConfirm = {
                // Persist card order to settings for backup/restore
                onEvent(ChartEvent.SetChartCardsOrderEvent(localChartsCardOrderRaw))
                showChartsCardsOrderDialog = false
            },
        )
    }

    // Ripartizione per metodo di pagamento con etichette tradotte, pronta per essere
    // renderizzata dallo stesso CategoryPieChartCard usato per entrate/uscite.
    val electronicLabel = stringResource(R.string.payment_type_electronic)
    val cashLabel = stringResource(R.string.payment_type_cash)
    val mealVouchersLabel = stringResource(R.string.payment_type_meal_vouchers)
    val paymentBreakdownByLabel =
        remember(chartData.paymentTypeBreakdown, electronicLabel, cashLabel, mealVouchersLabel) {
            chartData.paymentTypeBreakdown.mapKeys { (type, _) ->
                when (type) {
                    PaymentType.ELECTRONIC -> electronicLabel
                    PaymentType.CASH -> cashLabel
                    PaymentType.MEAL_VOUCHERS -> mealVouchersLabel
                }
            }
        }

    // Etichetta tradotta → metodo di pagamento, per risalire al gruppo nel ViewModel.
    val paymentTypeByLabel =
        remember(electronicLabel, cashLabel, mealVouchersLabel) {
            PaymentType.entries.associateBy { type ->
                when (type) {
                    PaymentType.ELECTRONIC -> electronicLabel
                    PaymentType.CASH -> cashLabel
                    PaymentType.MEAL_VOUCHERS -> mealVouchersLabel
                }
            }
        }

    // Categorie principali per importo assoluto, calcolate qui (nessun dato nuovo dal ViewModel).
    val topIncomeCategories =
        remember(chartData.incomeByCategory) {
            chartData.incomeByCategory.entries
                .sortedByDescending { abs(it.value) }
                .take(ChartsConstant.TOP_CATEGORIES_MAX_ENTRIES)
                .map { it.key to it.value }
        }
    val topExpenseCategories =
        remember(chartData.expenseByCategory) {
            chartData.expenseByCategory.entries
                .sortedByDescending { abs(it.value) }
                .take(ChartsConstant.TOP_CATEGORIES_MAX_ENTRIES)
                .map { it.key to it.value }
        }

    val pieChartHeight =
        if (adaptiveLayoutInfo.isCompact) {
            ChartsConstant.PIE_CHART_HEIGHT_COMPACT_DP.dp
        } else {
            ChartsConstant.PIE_CHART_HEIGHT_TABLET_DP.dp
        }
    val monthlyBarChartHeight =
        if (adaptiveLayoutInfo.isCompact) {
            ChartsConstant.BAR_CHART_HEIGHT_COMPACT_DP.dp
        } else {
            ChartsConstant.BAR_CHART_HEIGHT_TABLET_DP.dp
        }
    val yearlyBarChartHeight =
        if (adaptiveLayoutInfo.isCompact) {
            ChartsConstant.YEARLY_BAR_CHART_HEIGHT_COMPACT_DP.dp
        } else {
            ChartsConstant.YEARLY_BAR_CHART_HEIGHT_TABLET_DP.dp
        }

    // Function to render a single chart card based on type
    @Composable
    fun RenderChartCard(
        cardType: ChartCardType,
        showSpacer: Boolean = true,
        modifier: Modifier = Modifier,
    ) {
        when (cardType) {
            ChartCardType.SPENDING_FORECAST_CARD -> {
                SpendingForecastCard(chartData = chartData, modifier = modifier)
                if (showSpacer) VerticalSpacer(SpacingSize.MD)
            }

            ChartCardType.QUICK_STATS_CARD -> {
                QuickStatsCard(chartData = chartData, modifier = modifier)
                if (showSpacer) VerticalSpacer(SpacingSize.MD)
            }

            ChartCardType.DAILY_EXPENSE_CHART_CARD -> {
                DailyExpenseLineChartCard(chartData = chartData, modifier = modifier)
                if (showSpacer) VerticalSpacer(SpacingSize.MD)
            }

            ChartCardType.WEEKDAY_DISTRIBUTION_CARD -> {
                WeekdayExpenseCard(chartData = chartData, modifier = modifier)
                if (showSpacer) VerticalSpacer(SpacingSize.MD)
            }

            ChartCardType.INCOME_CATEGORY_PIE_CHART -> {
                if (chartData.incomeByCategory.isNotEmpty()) {
                    CategoryPieChartCard(
                        modifier = modifier,
                        title = stringResource(R.string.charts_income_by_category),
                        data = chartData.incomeByCategory,
                        maskMode = AmountMaskMode.PROTECT_SALARY,
                        translateKeys = true,
                        shareSubjectRes = R.string.share_categories_subject,
                        chartHeight = pieChartHeight,
                        zoomEnabled = zoomEnabled,
                        chartCardContainerColor = chartCardContainerColor,
                        fmt = fmt,
                        shareLabel = shareLabel,
                        context = context,
                        onShared = { onEvent(ChartEvent.LogChartSharedEvent) },
                        onCategorySelected = { category, amount, color ->
                            onEvent(ChartEvent.LogChartItemClickedEvent("pie_income", category))
                            onEvent(
                                ChartEvent.SelectChartCategoryEvent(
                                    categoryName = category,
                                    amount = amount,
                                    colorHex = color,
                                    isExpense = false,
                                ),
                            )
                        },
                    )
                    if (showSpacer) VerticalSpacer(SpacingSize.MD)
                }
            }

            ChartCardType.EXPENSE_CATEGORY_PIE_CHART -> {
                if (chartData.expenseByCategory.isNotEmpty()) {
                    CategoryPieChartCard(
                        modifier = modifier,
                        title = stringResource(R.string.charts_expense_by_category),
                        data = chartData.expenseByCategory,
                        maskMode = AmountMaskMode.NONE,
                        translateKeys = true,
                        shareSubjectRes = R.string.share_categories_subject,
                        chartHeight = pieChartHeight,
                        zoomEnabled = zoomEnabled,
                        chartCardContainerColor = chartCardContainerColor,
                        fmt = fmt,
                        shareLabel = shareLabel,
                        context = context,
                        onShared = { onEvent(ChartEvent.LogChartSharedEvent) },
                        onCategorySelected = { category, amount, color ->
                            onEvent(ChartEvent.LogChartItemClickedEvent("pie_expense", category))
                            onEvent(
                                ChartEvent.SelectChartCategoryEvent(
                                    categoryName = category,
                                    amount = amount,
                                    colorHex = color,
                                    isExpense = true,
                                ),
                            )
                        },
                    )
                    if (showSpacer) VerticalSpacer(SpacingSize.MD)
                }
            }

            ChartCardType.TOP_INCOME_CATEGORIES -> {
                if (topIncomeCategories.isNotEmpty()) {
                    TopCategoriesCard(
                        modifier = modifier,
                        title = stringResource(R.string.charts_top_income_categories),
                        entries = topIncomeCategories,
                        maskMode = AmountMaskMode.PROTECT_SALARY,
                        fmt = fmt,
                        chartCardContainerColor = chartCardContainerColor,
                    )
                    if (showSpacer) VerticalSpacer(SpacingSize.MD)
                }
            }

            ChartCardType.TOP_EXPENSE_CATEGORIES -> {
                if (topExpenseCategories.isNotEmpty()) {
                    TopCategoriesCard(
                        modifier = modifier,
                        title = stringResource(R.string.charts_top_expense_categories),
                        entries = topExpenseCategories,
                        maskMode = AmountMaskMode.NONE,
                        fmt = fmt,
                        chartCardContainerColor = chartCardContainerColor,
                    )
                    if (showSpacer) VerticalSpacer(SpacingSize.MD)
                }
            }

            ChartCardType.PAYMENT_TYPE_BREAKDOWN -> {
                if (paymentBreakdownByLabel.isNotEmpty()) {
                    CategoryPieChartCard(
                        modifier = modifier,
                        title = stringResource(R.string.charts_payment_breakdown_title),
                        data = paymentBreakdownByLabel,
                        maskMode = AmountMaskMode.NONE,
                        translateKeys = false,
                        shareSubjectRes = R.string.share_categories_subject,
                        chartHeight = pieChartHeight,
                        zoomEnabled = zoomEnabled,
                        chartCardContainerColor = chartCardContainerColor,
                        fmt = fmt,
                        shareLabel = shareLabel,
                        context = context,
                        onShared = { onEvent(ChartEvent.LogChartSharedEvent) },
                        onCategorySelected = { paymentLabel, amount, color ->
                            onEvent(ChartEvent.LogChartItemClickedEvent("payment_breakdown", paymentLabel))
                            onEvent(
                                ChartEvent.SelectChartCategoryEvent(
                                    categoryName = paymentLabel,
                                    amount = amount,
                                    colorHex = color,
                                    isExpense = true,
                                    paymentType = paymentTypeByLabel[paymentLabel],
                                ),
                            )
                        },
                    )
                    if (showSpacer) VerticalSpacer(SpacingSize.MD)
                }
            }

            ChartCardType.MONTHLY_BAR_CHART -> {
                if (chartData.monthlyData.isNotEmpty()) {
                    MonthlyBarChartCard(
                        modifier = modifier,
                        data = chartData.monthlyData,
                        chartHeight = monthlyBarChartHeight,
                        zoomEnabled = zoomEnabled,
                        chartCardContainerColor = chartCardContainerColor,
                        fmt = fmt,
                        shareLabel = shareLabel,
                        context = context,
                        onShared = { onEvent(ChartEvent.LogChartSharedEvent) },
                    )
                    if (showSpacer) VerticalSpacer(SpacingSize.MD)
                }
            }

            ChartCardType.YEARLY_BAR_CHART -> {
                if (chartData.yearlyData.isNotEmpty()) {
                    YearlyBarChartCard(
                        modifier = modifier,
                        data = chartData.yearlyData,
                        chartHeight = yearlyBarChartHeight,
                        zoomEnabled = zoomEnabled,
                        chartCardContainerColor = chartCardContainerColor,
                        fmt = fmt,
                        shareLabel = shareLabel,
                        context = context,
                        onShared = { onEvent(ChartEvent.LogChartSharedEvent) },
                    )
                    if (showSpacer) VerticalSpacer(SpacingSize.MD)
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.testTag("charts_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        start = padding.calculateStartPadding(LayoutDirection.Ltr) + 16.dp,
                        top = 4.dp,
                        end = padding.calculateEndPadding(LayoutDirection.Ltr) + 16.dp,
                        bottom = padding.calculateBottomPadding(),
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 80.dp),
            // Extra space for visibility
        ) {
            PeriodFilterCard(
                chartCardContainerColor = chartCardContainerColor,
                selectedPreset = selectedPreset,
                dateRange = dateRange,
                dateFormat = dateFormat,
                onPresetSelected = { index ->
                    selectedPreset = index
                    onEvent(ChartEvent.LogPresetFilterAppliedEvent)
                    onPresetSelected(index)
                },
                onShowFromPicker = { showFromPicker = true },
                onShowToPicker = { showToPicker = true },
            )
            VerticalSpacer(SpacingSize.MD)

            ChartsSummaryRow(chartData = chartData, fmt = fmt)
            VerticalSpacer(SpacingSize.MD)

            // Render all charts cards in custom order
            // FASE 2: 2-column layout for expanded screens without fold
            if (isGridLayout) {
                chartsCardOrder.chunked(2).forEach { pair ->
                    EqualHeightRow {
                        pair.forEach { cardType ->
                            RenderChartCard(
                                cardType = cardType,
                                showSpacer = false,
                                modifier = equalHeightCell(),
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                    VerticalSpacer(SpacingSize.MD)
                }
            } else {
                chartsCardOrder.forEach { cardType ->
                    RenderChartCard(cardType)
                }
            }

            // Empty state - shown when no data is available
            if (chartData.expenseByCategory.isEmpty() &&
                chartData.monthlyData.isEmpty() &&
                chartData.incomeByCategory.isEmpty()
            ) {
                VerticalSpacer(SpacingSize.XXL)
                AntEmptyState(
                    mascotRes = R.drawable.ic_ant_mascot,
                    title = stringResource(R.string.charts_no_data),
                    subtitle = stringResource(R.string.charts_empty_ant),
                )
            }
        }
    } // Closing Scaffold

    // Chart details bottom sheet for tap-to-details interaction
    ChartsDetailsBottomSheet(
        chartDetails = selectedChartDetails,
        onDismiss = { onEvent(ChartEvent.ClearChartSelectionEvent) },
    )

    // Date pickers
    if (showFromPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateRange.from)
        DatePickerDialog(
            onDismissRequest = { showFromPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let {
                            onEvent(ChartEvent.LogCustomDateFilterAppliedEvent)
                            onDateRangeChanged(it, dateRange.to)
                        }
                        selectedPreset = -1
                        showFromPicker = false
                    },
                ) { AppText(stringResource(R.string.dialog_ok)) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showFromPicker = false
                    },
                ) { AppText(stringResource(R.string.common_cancel)) }
            },
        ) { DatePicker(state = state) }
    }
    if (showToPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateRange.to)
        DatePickerDialog(
            onDismissRequest = { showToPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let {
                            onEvent(ChartEvent.LogCustomDateFilterAppliedEvent)
                            onDateRangeChanged(dateRange.from, it)
                        }
                        selectedPreset = -1
                        showToPicker = false
                    },
                ) { AppText(stringResource(R.string.dialog_ok)) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showToPicker = false
                    },
                ) { AppText(stringResource(R.string.common_cancel)) }
            },
        ) { DatePicker(state = state) }
    }
}

@Preview(showBackground = true, name = "ChartsContent - Light")
@Composable
private fun ChartsContentLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsContent(
            chartData = ChartData(),
            dateRange = DateRange(0L, 0L),
            chartsCardOrderRaw = ChartsConstant.DEFAULT_CHARTS_CARDS_ORDER,
        )
    }
}

@Preview(showBackground = true, name = "ChartsContent - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChartsContentDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ChartsContent(
            chartData = ChartData(),
            dateRange = DateRange(0L, 0L),
            chartsCardOrderRaw = ChartsConstant.DEFAULT_CHARTS_CARDS_ORDER,
        )
    }
}

@Preview(showBackground = true, name = "ChartsContent - 2x", fontScale = 2.0f)
@Composable
private fun ChartsContentLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsContent(
            chartData = ChartData(),
            dateRange = DateRange(0L, 0L),
            chartsCardOrderRaw = ChartsConstant.DEFAULT_CHARTS_CARDS_ORDER,
        )
    }
}
