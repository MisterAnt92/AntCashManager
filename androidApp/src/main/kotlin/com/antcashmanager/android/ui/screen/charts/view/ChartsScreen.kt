package com.antcashmanager.android.ui.screen.charts.view

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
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
import com.antcashmanager.android.ui.components.layout.LocalDisplayFeatures
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.layout.rememberAdaptiveLayoutInfo
import com.antcashmanager.android.ui.components.state.AntEmptyState
import com.antcashmanager.android.ui.components.state.AntErrorState
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.charts.ChartData
import com.antcashmanager.android.ui.screen.charts.ChartDetailsData
import com.antcashmanager.android.ui.screen.charts.ChartEvent
import com.antcashmanager.android.ui.screen.charts.ChartsConstant
import com.antcashmanager.android.ui.screen.charts.ChartsViewModel
import com.antcashmanager.android.ui.screen.charts.MonthlyAmount
import com.antcashmanager.android.ui.screen.charts.YearlyAmount
import com.antcashmanager.android.ui.theme.ThemeConstants
import com.antcashmanager.android.util.LocalAmountsMasked
import com.antcashmanager.android.util.LocalCurrencyFormat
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
import com.antcashmanager.android.ui.components.layout.AdaptiveLayoutInfo
import com.antcashmanager.android.ui.components.card.EqualHeightRow
import com.antcashmanager.android.ui.components.card.equalHeightCell
import com.antcashmanager.android.ui.screen.charts.model.ChartCardType
import com.antcashmanager.android.ui.screen.common.DateRangePreset

@Composable
fun ChartsScreen() {
    Logger.d(tag = "ChartsScreen") { "Displaying ChartsScreen" }
    val viewModel: ChartsViewModel = koinViewModel()
    val appLocale = LocalLocale.current
    LaunchedEffect(appLocale) {
        viewModel.emitEvent(ChartEvent.UpdateLocaleEvent(appLocale.toLanguageTag()))
    }
    val state by viewModel.state.collectAsStateWithLifecycle()

    ChartsContent(
        chartData = state.chartData,
        dateRange = state.dateRange,
        initialPresetIndex = state.selectedPresetIndex,
        zoomEnabled = state.chartsZoomEnabled,
        chartsCardOrderRaw = state.chartsCardOrder,
        errorState = state.errorState,
        isLoading = state.isLoading,
        onDateRangeChanged = { from, to -> viewModel.emitEvent(ChartEvent.SetDateRangeEvent(from, to)) },
        onPresetSelected = { presetIndex -> viewModel.emitEvent(ChartEvent.SetPresetRangeEvent(presetIndex)) },
        selectedChartDetails = state.selectedChartDetails,
        onEvent = viewModel::emitEvent,
    )
}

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

// ══════════════════════════════════════════════════════════════════════════════
// SECTIONS
// ══════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeriodFilterCard(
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
private fun ChartsSummaryRow(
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
private fun CategoryPieChartCard(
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
private fun TopCategoriesCard(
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
private fun MonthlyBarChartCard(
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
private fun YearlyBarChartCard(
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
private fun SummaryCard(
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
                                if (state.amount >= 0) Color(0xFF4CAF50) else Color(0xFFF44336),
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

private data class SummaryCardState(
    val label: String,
    val amount: Double,
    val containerColor: Color,
    val contentColor: Color,
    val fmt: CurrencyFormat,
    val isBalance: Boolean = false,
    val includesIncome: Boolean = true,
)

@Preview(showBackground = true, name = "ChartsContent - Light")
@Composable
private fun ChartsContentLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsContent(
            chartData = ChartData(totalIncome = 2500.0, totalExpense = 1800.0, expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0), monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)), yearlyData = listOf(YearlyAmount(2024, "2024", 14000.0, 11000.0))),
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
            chartData = ChartData(totalIncome = 2500.0, totalExpense = 1800.0, expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0), monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)), yearlyData = listOf(YearlyAmount(2024, "2024", 14000.0, 11000.0))),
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
            chartData = ChartData(totalIncome = 2500.0, totalExpense = 1800.0, expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0), monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)), yearlyData = listOf(YearlyAmount(2024, "2024", 14000.0, 11000.0))),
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
        ChartsSummaryRow(chartData = ChartData(totalIncome = 2500.0, totalExpense = 1800.0, expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0), monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)), yearlyData = listOf(YearlyAmount(2024, "2024", 14000.0, 11000.0))), fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."))
    }
}

@Preview(showBackground = true, name = "ChartsSummaryRow - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChartsSummaryRowDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ChartsSummaryRow(chartData = ChartData(totalIncome = 2500.0, totalExpense = 1800.0, expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0), monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)), yearlyData = listOf(YearlyAmount(2024, "2024", 14000.0, 11000.0))), fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."))
    }
}

@Preview(showBackground = true, name = "ChartsSummaryRow - 2x", fontScale = 2.0f)
@Composable
private fun ChartsSummaryRowLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsSummaryRow(chartData = ChartData(totalIncome = 2500.0, totalExpense = 1800.0, expenseByCategory = mapOf("Spesa" to 420.0, "Casa" to 310.0), monthlyData = listOf(MonthlyAmount("Gen", 1200.0, 900.0), MonthlyAmount("Feb", 1300.0, 900.0)), yearlyData = listOf(YearlyAmount(2024, "2024", 14000.0, 11000.0))), fmt = CurrencyFormat(currencySymbol = "€", decimalDigits = 2, decimalSeparator = ",", thousandsSeparator = "."))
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
