package com.antcashmanager.android.ui.screen.settings.displaySettings.view

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.compose.layout.rememberAdaptiveLayoutInfo
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayConstant
import com.antcashmanager.android.ui.screen.settings.displaySettings.translateSeparatorOptions
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.ChartsDisplaySection
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.FormattingSection
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.HomeDisplaySection
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.OtherSection
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.PaymentTypeSection
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.TransactionsDisplaySection
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.WidgetsDisplaySection
import com.antcashmanager.android.ui.screen.settings.view.CurrencySymbolDialog
import com.antcashmanager.android.ui.screen.settings.view.DateFormatDialog
import com.antcashmanager.android.ui.screen.settings.view.DecimalDigitsDialog
import com.antcashmanager.android.ui.screen.settings.view.MealVoucherDialog
import com.antcashmanager.android.ui.screen.settings.view.SeparatorDialog
import com.antcashmanager.android.ui.screen.settings.view.TransactionDisplayDialog
import com.antcashmanager.android.ui.screen.settings.view.WidgetBackgroundColorDialog
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.CurrencyFormat
import com.antcashmanager.domain.model.TransactionDisplayType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DisplayContent(
    currencySymbol: String,
    onCurrencySymbolSelected: (String) -> Unit,
    decimalDigits: Int,
    onDecimalDigitsSelected: (Int) -> Unit,
    decimalSeparator: String,
    onDecimalSeparatorSelected: (String) -> Unit,
    thousandsSeparator: String,
    onThousandsSeparatorSelected: (String) -> Unit,
    mealVoucherValue: Double,
    onMealVoucherValueSelected: (Double) -> Unit,
    showTransactionNotes: Boolean,
    onShowTransactionNotesChanged: (Boolean) -> Unit,
    maskAmounts: Boolean,
    onMaskAmountsChanged: (Boolean) -> Unit,
    showChartsSection: Boolean,
    onShowChartsSectionChanged: (Boolean) -> Unit,
    chartsZoomEnabled: Boolean,
    onChartsZoomEnabledChanged: (Boolean) -> Unit,
    dateFormat: String,
    onDateFormatSelected: (String) -> Unit,
    showPaymentTypeBreakdown: Boolean,
    onShowPaymentTypeBreakdownChanged: (Boolean) -> Unit,
    showQuickInsightsCard: Boolean,
    onShowQuickInsightsCardChanged: (Boolean) -> Unit,
    showRealBalanceCard: Boolean,
    onShowRealBalanceCardChanged: (Boolean) -> Unit,
    defaultPaymentType: String,
    onDefaultPaymentTypeSelected: (String) -> Unit,
    transactionDisplayType: TransactionDisplayType,
    onTransactionDisplayTypeSelected: (TransactionDisplayType) -> Unit,
    transactionsTransactionDisplayType: TransactionDisplayType,
    onTransactionsTransactionDisplayTypeSelected: (TransactionDisplayType) -> Unit,
    widgetBackgroundColor: Long,
    onWidgetBackgroundColorSelected: (Long) -> Unit,
    widgetOpacity: Int,
    onWidgetOpacityChanged: (Int) -> Unit,
    useDynamicColor: Boolean = false,
    onUseDynamicColorChanged: (Boolean) -> Unit = {},
    onResetAllPreferences: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showDecimalDigitsDialog by remember { mutableStateOf(false) }
    var showDecimalSeparatorDialog by remember { mutableStateOf(false) }
    var showThousandsSeparatorDialog by remember { mutableStateOf(false) }
    var showMealVoucherDialog by remember { mutableStateOf(false) }
    var showPaymentTypeDialog by remember { mutableStateOf(false) }
    var showDateFormatDialog by remember { mutableStateOf(false) }
    var showResetPreferencesDialog by remember { mutableStateOf(false) }
    var showTransactionDisplayDialog by remember { mutableStateOf(false) }
    var showTransactionsDisplayDialog by remember { mutableStateOf(false) }
    var showWidgetBackgroundColorDialog by remember { mutableStateOf(false) }
    val adaptiveLayoutInfo = rememberAdaptiveLayoutInfo()
    val handleShowQuickInsightsCardChanged: (Boolean) -> Unit = { show ->
        onShowQuickInsightsCardChanged(show)
    }
    val handleShowRealBalanceCardChanged: (Boolean) -> Unit = { show ->
        onShowRealBalanceCardChanged(show)
    }
    val handleShowChartsSectionChanged: (Boolean) -> Unit = { show ->
        onShowChartsSectionChanged(show)
    }
    val handleChartsZoomEnabledChanged: (Boolean) -> Unit = { enabled ->
        onChartsZoomEnabledChanged(enabled)
    }
    val handleShowPaymentTypeBreakdownChanged: (Boolean) -> Unit = { show ->
        onShowPaymentTypeBreakdownChanged(show)
    }
    val handleShowTransactionNotesChanged: (Boolean) -> Unit = { show ->
        onShowTransactionNotesChanged(show)
    }
    val handleMaskAmountsChanged: (Boolean) -> Unit = { mask ->
        onMaskAmountsChanged(mask)
    }
    val handleWidgetBackgroundColorSelected: (Long) -> Unit = { color ->
        onWidgetBackgroundColorSelected(color)
        showWidgetBackgroundColorDialog = false
    }
    val handleWidgetOpacityChanged: (Int) -> Unit = { opacity ->
        onWidgetOpacityChanged(opacity)
    }

    Scaffold(
        modifier = Modifier.testTag("display_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { AppText(stringResource(R.string.settings_display)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (adaptiveLayoutInfo.isCompact) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        start =
                            innerPadding.calculateStartPadding(LayoutDirection.Ltr) +
                                DisplayConstant.CONTENT_HORIZONTAL_PADDING_DP.dp,
                        top = innerPadding.calculateTopPadding() + DisplayConstant.CONTENT_TOP_PADDING_DP.dp,
                        end =
                            innerPadding.calculateEndPadding(LayoutDirection.Ltr) +
                                DisplayConstant.CONTENT_HORIZONTAL_PADDING_DP.dp,
                        bottom = innerPadding.calculateBottomPadding() + DisplayConstant.CONTENT_BOTTOM_PADDING_DP.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FormattingSection(
                        currencySymbol = currencySymbol,
                        decimalDigits = decimalDigits,
                        decimalSeparator = decimalSeparator,
                        thousandsSeparator = thousandsSeparator,
                        onShowCurrencyDialog = { showCurrencyDialog = true },
                        onShowDecimalDigitsDialog = { showDecimalDigitsDialog = true },
                        onShowDecimalSeparatorDialog = { showDecimalSeparatorDialog = true },
                        onShowThousandsSeparatorDialog = { showThousandsSeparatorDialog = true },
                        dateFormat = dateFormat,
                        onShowDateFormatDialog = { showDateFormatDialog = true },
                    )
                }

                item {
                    PaymentTypeSection(
                        currencySymbol = currencySymbol,
                        decimalDigits = decimalDigits,
                        decimalSeparator = decimalSeparator,
                        thousandsSeparator = thousandsSeparator,
                        mealVoucherValue = mealVoucherValue,
                        onShowMealVoucherDialog = { showMealVoucherDialog = true },
                        defaultPaymentType = defaultPaymentType,
                        onShowPaymentTypeDialog = { showPaymentTypeDialog = true },
                    )
                }

                item {
                    ChartsDisplaySection(
                        showChartsSection = showChartsSection,
                        onShowChartsSectionChanged = handleShowChartsSectionChanged,
                        chartsZoomEnabled = chartsZoomEnabled,
                        onChartsZoomEnabledChanged = handleChartsZoomEnabledChanged,
                    )
                }

                item {
                    HomeDisplaySection(
                        showPaymentTypeBreakdown = showPaymentTypeBreakdown,
                        onShowPaymentTypeBreakdownChanged = handleShowPaymentTypeBreakdownChanged,
                        showQuickInsightsCard = showQuickInsightsCard,
                        onShowQuickInsightsCardChanged = handleShowQuickInsightsCardChanged,
                        showRealBalanceCard = showRealBalanceCard,
                        onShowRealBalanceCardChanged = handleShowRealBalanceCardChanged,
                        transactionDisplayType = transactionDisplayType,
                        onShowTransactionDisplayDialog = { showTransactionDisplayDialog = true },
                    )
                }

                item {
                    TransactionsDisplaySection(
                        transactionDisplayType = transactionsTransactionDisplayType,
                        onShowTransactionDisplayDialog = { showTransactionsDisplayDialog = true },
                    )
                }

                item {
                    OtherSection(
                        showTransactionNotes = showTransactionNotes,
                        onShowTransactionNotesChanged = handleShowTransactionNotesChanged,
                        maskAmounts = maskAmounts,
                        onMaskAmountsChanged = handleMaskAmountsChanged,
                        useDynamicColor = useDynamicColor,
                        onUseDynamicColorChanged = onUseDynamicColorChanged,
                        onShowResetPreferencesDialog = { showResetPreferencesDialog = true },
                    )
                }

                item {
                    WidgetsDisplaySection(
                        widgetBackgroundColor = widgetBackgroundColor,
                        onShowWidgetBackgroundColorDialog = {
                            showWidgetBackgroundColorDialog = true
                        },
                        widgetOpacity = widgetOpacity,
                        onWidgetOpacityChanged = handleWidgetOpacityChanged,
                    )
                }

                item { Surface(modifier = Modifier.height(24.dp)) { } }
            }
        } else {
            Row(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            start =
                                innerPadding.calculateStartPadding(LayoutDirection.Ltr) +
                                    DisplayConstant.CONTENT_HORIZONTAL_PADDING_DP.dp,
                            top = innerPadding.calculateTopPadding() + DisplayConstant.CONTENT_TOP_PADDING_DP.dp,
                            end =
                                innerPadding.calculateEndPadding(LayoutDirection.Ltr) +
                                    DisplayConstant.CONTENT_HORIZONTAL_PADDING_DP.dp,
                            bottom =
                                innerPadding.calculateBottomPadding() + DisplayConstant.CONTENT_BOTTOM_PADDING_DP.dp,
                        )
                        .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(DisplayConstant.TABLET_COLUMNS_SPACING_DP.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FormattingSection(
                        currencySymbol = currencySymbol,
                        decimalDigits = decimalDigits,
                        decimalSeparator = decimalSeparator,
                        thousandsSeparator = thousandsSeparator,
                        onShowCurrencyDialog = { showCurrencyDialog = true },
                        onShowDecimalDigitsDialog = { showDecimalDigitsDialog = true },
                        onShowDecimalSeparatorDialog = { showDecimalSeparatorDialog = true },
                        onShowThousandsSeparatorDialog = { showThousandsSeparatorDialog = true },
                        dateFormat = dateFormat,
                        onShowDateFormatDialog = { showDateFormatDialog = true },
                    )
                    PaymentTypeSection(
                        currencySymbol = currencySymbol,
                        decimalDigits = decimalDigits,
                        decimalSeparator = decimalSeparator,
                        thousandsSeparator = thousandsSeparator,
                        mealVoucherValue = mealVoucherValue,
                        onShowMealVoucherDialog = { showMealVoucherDialog = true },
                        defaultPaymentType = defaultPaymentType,
                        onShowPaymentTypeDialog = { showPaymentTypeDialog = true },
                    )
                    TransactionsDisplaySection(
                        transactionDisplayType = transactionsTransactionDisplayType,
                        onShowTransactionDisplayDialog = { showTransactionsDisplayDialog = true },
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChartsDisplaySection(
                        showChartsSection = showChartsSection,
                        onShowChartsSectionChanged = handleShowChartsSectionChanged,
                        chartsZoomEnabled = chartsZoomEnabled,
                        onChartsZoomEnabledChanged = handleChartsZoomEnabledChanged,
                    )
                    HomeDisplaySection(
                        showPaymentTypeBreakdown = showPaymentTypeBreakdown,
                        onShowPaymentTypeBreakdownChanged = handleShowPaymentTypeBreakdownChanged,
                        showQuickInsightsCard = showQuickInsightsCard,
                        onShowQuickInsightsCardChanged = handleShowQuickInsightsCardChanged,
                        showRealBalanceCard = showRealBalanceCard,
                        onShowRealBalanceCardChanged = handleShowRealBalanceCardChanged,
                        transactionDisplayType = transactionDisplayType,
                        onShowTransactionDisplayDialog = { showTransactionDisplayDialog = true },
                    )
                    OtherSection(
                        showTransactionNotes = showTransactionNotes,
                        onShowTransactionNotesChanged = handleShowTransactionNotesChanged,
                        maskAmounts = maskAmounts,
                        onMaskAmountsChanged = handleMaskAmountsChanged,
                        useDynamicColor = useDynamicColor,
                        onUseDynamicColorChanged = onUseDynamicColorChanged,
                        onShowResetPreferencesDialog = { showResetPreferencesDialog = true },
                    )
                    WidgetsDisplaySection(
                        widgetBackgroundColor = widgetBackgroundColor,
                        onShowWidgetBackgroundColorDialog = {
                            showWidgetBackgroundColorDialog = true
                        },
                        widgetOpacity = widgetOpacity,
                        onWidgetOpacityChanged = handleWidgetOpacityChanged,
                    )
                }
            }
        }
    }

    // Local handlers for dialog results to avoid complex inline lambdas and satisfy detekt
    val handleCurrencySelected: (String) -> Unit = { symbol ->
        onCurrencySymbolSelected(symbol)
        showCurrencyDialog = false
    }
    val dismissCurrency: () -> Unit = { showCurrencyDialog = false }

    val handleDecimalDigitsSelected: (Int) -> Unit = { digits ->
        onDecimalDigitsSelected(digits)
        showDecimalDigitsDialog = false
    }
    val dismissDecimalDigits: () -> Unit = { showDecimalDigitsDialog = false }

    val handleDecimalSeparatorSelected: (String) -> Unit = { value ->
        onDecimalSeparatorSelected(value)
        showDecimalSeparatorDialog = false
    }
    val dismissDecimalSeparator: () -> Unit = { showDecimalSeparatorDialog = false }

    val handleThousandsSeparatorSelected: (String) -> Unit = { value ->
        onThousandsSeparatorSelected(value)
        showThousandsSeparatorDialog = false
    }
    val dismissThousandsSeparator: () -> Unit = { showThousandsSeparatorDialog = false }

    val handleMealVoucherValueSelected: (Double) -> Unit = { value ->
        onMealVoucherValueSelected(value)
        showMealVoucherDialog = false
    }
    val dismissMealVoucher: () -> Unit = { showMealVoucherDialog = false }

    val handlePaymentTypeSelected: (String) -> Unit = { paymentType ->
        onDefaultPaymentTypeSelected(paymentType)
        showPaymentTypeDialog = false
    }
    val dismissPaymentType: () -> Unit = { showPaymentTypeDialog = false }

    val handleDateFormatSelected: (String) -> Unit = { fmt ->
        onDateFormatSelected(fmt)
        showDateFormatDialog = false
    }
    val dismissDateFormat: () -> Unit = { showDateFormatDialog = false }

    if (showResetPreferencesDialog) {
        AlertDialog(
            onDismissRequest = { showResetPreferencesDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = { AppText(stringResource(R.string.dialog_reset_preferences_title)) },
            text = {
                AppText(
                    stringResource(R.string.dialog_reset_preferences_message),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetAllPreferences()
                        showResetPreferencesDialog = false
                    },
                ) {
                    AppText(
                        stringResource(R.string.dialog_reset),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetPreferencesDialog = false }) {
                    AppText(stringResource(R.string.common_cancel))
                }
            },
        )
    }

    val handleTransactionDisplaySelected: (TransactionDisplayType) -> Unit = { t ->
        onTransactionDisplayTypeSelected(t)
        showTransactionDisplayDialog = false
    }
    val dismissTransactionDisplay: () -> Unit = { showTransactionDisplayDialog = false }

    val handleTransactionsDisplaySelected: (TransactionDisplayType) -> Unit = { t ->
        onTransactionsTransactionDisplayTypeSelected(t)
        showTransactionsDisplayDialog = false
    }
    val dismissTransactionsDisplay: () -> Unit = { showTransactionsDisplayDialog = false }

    if (showCurrencyDialog) {
        CurrencySymbolDialog(
            currentSymbol = currencySymbol,
            onSymbolSelected = handleCurrencySelected,
            onDismiss = dismissCurrency,
        )
    }

    if (showDecimalDigitsDialog) {
        DecimalDigitsDialog(
            currentDigits = decimalDigits,
            onDigitsSelected = handleDecimalDigitsSelected,
            onDismiss = dismissDecimalDigits,
        )
    }

    if (showDecimalSeparatorDialog) {
        SeparatorDialog(
            title = stringResource(R.string.dialog_choose_decimal_separator),
            options =
                translateSeparatorOptions(
                    CurrencyFormat.DECIMAL_SEPARATORS.filter {
                        it.first !=
                            thousandsSeparator
                    },
                ),
            currentValue = decimalSeparator,
            onSelected = handleDecimalSeparatorSelected,
            onDismiss = dismissDecimalSeparator,
        )
    }

    if (showThousandsSeparatorDialog) {
        SeparatorDialog(
            title = stringResource(R.string.dialog_choose_thousands_separator),
            options =
                translateSeparatorOptions(
                    CurrencyFormat.THOUSANDS_SEPARATORS.filter {
                        it.first !=
                            decimalSeparator
                    },
                ),
            currentValue = thousandsSeparator,
            onSelected = handleThousandsSeparatorSelected,
            onDismiss = dismissThousandsSeparator,
        )
    }

    if (showMealVoucherDialog) {
        MealVoucherDialog(
            currentValue = mealVoucherValue,
            onDismiss = dismissMealVoucher,
            onConfirm = handleMealVoucherValueSelected,
        )
    }

    if (showPaymentTypeDialog) {
        val paymentTypeOptions =
            listOf(
                Triple("ELECTRONIC", stringResource(R.string.payment_type_electronic), Icons.Default.Payment),
                Triple("CASH", stringResource(R.string.payment_type_cash), Icons.Default.MonetizationOn),
                Triple("MEAL_VOUCHERS", stringResource(R.string.payment_type_meal_vouchers), Icons.Default.Restaurant),
            )

        AlertDialog(
            onDismissRequest = dismissPaymentType,
            title = { AppText(stringResource(R.string.dialog_payment_type_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    paymentTypeOptions.forEach { (typeKey, typeLabel, typeIcon) ->
                        Surface(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = 2.dp,
                                        color =
                                            if (defaultPaymentType == typeKey) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outline
                                            },
                                        shape = RoundedCornerShape(8.dp),
                                    ),
                            color =
                                if (defaultPaymentType == typeKey) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                            onClick = { handlePaymentTypeSelected(typeKey) },
                        ) {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = typeIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint =
                                        if (defaultPaymentType == typeKey) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                )

                                AppText(
                                    text = typeLabel,
                                    modifier = Modifier.weight(1f),
                                    color =
                                        if (defaultPaymentType == typeKey) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                    fontWeight =
                                        if (defaultPaymentType == typeKey) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        },
                                )

                                if (defaultPaymentType == typeKey) {
                                    AppText(
                                        text = "✓",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = dismissPaymentType) {
                    AppText(stringResource(R.string.common_close))
                }
            },
        )
    }

    if (showDateFormatDialog) {
        DateFormatDialog(
            currentFormat = dateFormat,
            onFormatSelected = handleDateFormatSelected,
            onDismiss = dismissDateFormat,
        )
    }

    if (showTransactionDisplayDialog) {
        TransactionDisplayDialog(
            currentDisplayType = transactionDisplayType,
            onDisplayTypeSelected = handleTransactionDisplaySelected,
            onDismiss = dismissTransactionDisplay,
        )
    }

    if (showTransactionsDisplayDialog) {
        TransactionDisplayDialog(
            currentDisplayType = transactionsTransactionDisplayType,
            onDisplayTypeSelected = handleTransactionsDisplaySelected,
            onDismiss = dismissTransactionsDisplay,
        )
    }

    if (showWidgetBackgroundColorDialog) {
        WidgetBackgroundColorDialog(
            currentColor = widgetBackgroundColor,
            onColorSelected = handleWidgetBackgroundColorSelected,
            onDismiss = { showWidgetBackgroundColorDialog = false },
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, name = "DisplayScreen - 7 inch", widthDp = 600, heightDp = 960)
@Preview(showBackground = true, name = "DisplayScreen - 10 inch", widthDp = 840, heightDp = 1280)
@Composable
private fun DisplayContentPreview() {
    AntCashManagerTheme {
        DisplayContent(
            currencySymbol = "\u20ac",
            onCurrencySymbolSelected = {},
            decimalDigits = 2,
            onDecimalDigitsSelected = {},
            decimalSeparator = ",",
            onDecimalSeparatorSelected = {},
            thousandsSeparator = "",
            onThousandsSeparatorSelected = {},
            mealVoucherValue = 5.29,
            onMealVoucherValueSelected = {},
            showTransactionNotes = true,
            onShowTransactionNotesChanged = {},
            maskAmounts = false,
            onMaskAmountsChanged = {},
            showChartsSection = true,
            onShowChartsSectionChanged = {},
            chartsZoomEnabled = false,
            onChartsZoomEnabledChanged = {},
            dateFormat = "dd/MM/yyyy",
            onDateFormatSelected = {},
            showPaymentTypeBreakdown = true,
            onShowPaymentTypeBreakdownChanged = {},
            showQuickInsightsCard = false,
            onShowQuickInsightsCardChanged = {},
            showRealBalanceCard = true,
            onShowRealBalanceCardChanged = {},
            defaultPaymentType = "ELECTRONIC",
            onDefaultPaymentTypeSelected = {},
            transactionDisplayType = TransactionDisplayType.TREND,
            onTransactionDisplayTypeSelected = {},
            transactionsTransactionDisplayType = TransactionDisplayType.TREND,
            onTransactionsTransactionDisplayTypeSelected = {},
            widgetBackgroundColor = 0xFFFFFFFFL,
            onWidgetBackgroundColorSelected = {},
            widgetOpacity = 100,
            onWidgetOpacityChanged = {},
            onResetAllPreferences = {},
            onNavigateBack = {},
        )
    }
}
