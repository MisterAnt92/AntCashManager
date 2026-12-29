package com.antcashmanager.android.ui.screen.settings.displaySettings

import android.content.res.Configuration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.safePopBackStack
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.DisplayContent
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.HomeDisplaySection
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.OtherSection
import com.antcashmanager.android.ui.screen.settings.displaySettings.view.TransactionsDisplaySection
import com.antcashmanager.compose.theme.AntCashManagerTheme
import org.koin.androidx.compose.koinViewModel

/**
 * Screen wrapper per la schermata "Visualizzazione".
 * Si occupa di creare il ViewModel, raccogliere gli StateFlow e passare i
 * valori al composable di presentazione `DisplayContent`.
 *
 * @param settingsRepository repository per le impostazioni (iniettato manualmente)
 * @param navController NavController per la navigazione
 */
/**
 * Route: binds [DisplayViewModel] from Koin and forwards state to [DisplayScreen].
 * Glue only, no UI of its own.
 */
@Composable
fun DisplayRoute(navController: NavController) {
    val viewModel: DisplayViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    DisplayScreen(state = state, onEvent = viewModel::emitEvent, navController = navController)
}

/** Stateless display settings screen: all data comes from [state], all actions go to [onEvent]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DisplayScreen(
    state: DisplayState,
    onEvent: (DisplayEvent) -> Unit,
    navController: NavController,
) {
    val currencySymbol = state.currencySymbol
    val decimalDigits = state.decimalDigits
    val decimalSeparator = state.decimalSeparator
    val thousandsSeparator = state.thousandsSeparator
    val mealVoucherValue = state.mealVoucherValue
    val showChartsSection = state.showChartsSection
    val dateFormat = state.dateFormat
    val showTransactionNotes = state.showTransactionNotes
    val maskAmounts = state.maskAmounts
    val showPaymentTypeBreakdown = state.showPaymentTypeBreakdown
    val showQuickInsightsCard = state.showQuickInsightsCard
    val showRealBalanceCard = state.showRealBalanceCard
    val defaultPaymentType = state.defaultPaymentType
    val transactionDisplayType = state.transactionDisplayType
    val transactionsTransactionDisplayType = state.transactionsTransactionDisplayType
    val chartsZoomEnabled = state.chartsZoomEnabled
    val widgetBackgroundColor = state.widgetBackgroundColor
    val widgetOpacity = state.widgetOpacity
    val useDynamicColor = state.useDynamicColor
    DisplayContent(
        currencySymbol = currencySymbol,
        onCurrencySymbolSelected = { onEvent(DisplayEvent.SetCurrencySymbolEvent(it)) },
        decimalDigits = decimalDigits,
        onDecimalDigitsSelected = { onEvent(DisplayEvent.SetDecimalDigitsEvent(it)) },
        decimalSeparator = decimalSeparator,
        onDecimalSeparatorSelected = { onEvent(DisplayEvent.SetDecimalSeparatorEvent(it)) },
        thousandsSeparator = thousandsSeparator,
        onThousandsSeparatorSelected = { onEvent(DisplayEvent.SetThousandsSeparatorEvent(it)) },
        mealVoucherValue = mealVoucherValue,
        onMealVoucherValueSelected = { onEvent(DisplayEvent.SetMealVoucherValueEvent(it)) },
        showTransactionNotes = showTransactionNotes,
        onShowTransactionNotesChanged = { onEvent(DisplayEvent.SetShowTransactionNotesEvent(it)) },
        maskAmounts = maskAmounts,
        onMaskAmountsChanged = { onEvent(DisplayEvent.SetMaskAmountsEvent(it)) },
        showChartsSection = showChartsSection,
        onShowChartsSectionChanged = { onEvent(DisplayEvent.SetShowChartsSectionEvent(it)) },
        chartsZoomEnabled = chartsZoomEnabled,
        onChartsZoomEnabledChanged = { onEvent(DisplayEvent.SetChartsZoomEnabledEvent(it)) },
        dateFormat = dateFormat,
        onDateFormatSelected = { onEvent(DisplayEvent.SetDateFormatEvent(it)) },
        showPaymentTypeBreakdown = showPaymentTypeBreakdown,
        onShowPaymentTypeBreakdownChanged = { onEvent(DisplayEvent.SetShowPaymentTypeBreakdownEvent(it)) },
        showQuickInsightsCard = showQuickInsightsCard,
        onShowQuickInsightsCardChanged = { onEvent(DisplayEvent.SetShowQuickInsightsCardEvent(it)) },
        showRealBalanceCard = showRealBalanceCard,
        onShowRealBalanceCardChanged = { onEvent(DisplayEvent.SetShowRealBalanceCardEvent(it)) },
        defaultPaymentType = defaultPaymentType,
        onDefaultPaymentTypeSelected = { onEvent(DisplayEvent.SetDefaultPaymentTypeEvent(it)) },
        transactionDisplayType = transactionDisplayType,
        onTransactionDisplayTypeSelected = { onEvent(DisplayEvent.SetTransactionDisplayTypeEvent(it)) },
        transactionsTransactionDisplayType = transactionsTransactionDisplayType,
        onTransactionsTransactionDisplayTypeSelected = {
            onEvent(DisplayEvent.SetTransactionsTransactionDisplayTypeEvent(it))
        },
        widgetBackgroundColor = widgetBackgroundColor,
        onWidgetBackgroundColorSelected = { onEvent(DisplayEvent.SetWidgetBackgroundColorEvent(it)) },
        widgetOpacity = widgetOpacity,
        onWidgetOpacityChanged = { onEvent(DisplayEvent.SetWidgetOpacityEvent(it)) },
        useDynamicColor = useDynamicColor,
        onUseDynamicColorChanged = { onEvent(DisplayEvent.SetUseDynamicColorEvent(it)) },
        onResetAllPreferences = { onEvent(DisplayEvent.ResetAllPreferencesEvent) },
        onNavigateBack = { navController.safePopBackStack() },
    )
}
/**
 * Composable che rappresenta il contenuto della schermata "Visualizzazione".
 * È stato scomposto in sotto-sezioni (`CurrencySection`, `DateSection`,
 * `ChartsSection`, `HomeDisplaySection`, `TransactionsDisplaySection`, `OtherSection`) per migliorare la
 * testabilità e ridurre la complessità (detekt warnings).
 *
 * I dialog vengono mostrati da variabili locali di stato e sono definiti in
 * `com.antcashmanager.android.ui.screen.settings.view.SettingsDialogs.kt`.
 */
@Composable
fun translateSeparatorOptions(options: List<Pair<String, String>>): List<Pair<String, String>> {
    val comma = stringResource(R.string.settings_separator_comma)
    val period = stringResource(R.string.settings_separator_period)
    val space = stringResource(R.string.settings_separator_space)
    val none = stringResource(R.string.settings_separator_none)

    return options.map { (value, label) ->
        value to
            when (label) {
                "Comma (,)" -> comma
                "Period (.)" -> period
                "Space" -> space
                "None" -> none
                else -> label
            }
    }
}

// Dialog implementations moved to SettingsDialogs.kt

@Preview(showBackground = true, name = "translateSeparatorOptions - Light")
@Composable
private fun translateSeparatorOptionsLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Text(translateSeparatorOptions(listOf("," to "Comma (,)", "." to "Period (.)")).joinToString { it.second })
    }
}

@Preview(showBackground = true, name = "translateSeparatorOptions - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun translateSeparatorOptionsDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        Text(translateSeparatorOptions(listOf("," to "Comma (,)", "." to "Period (.)")).joinToString { it.second })
    }
}

@Preview(showBackground = true, name = "translateSeparatorOptions - 2x", fontScale = 2.0f)
@Composable
private fun translateSeparatorOptionsLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Text(translateSeparatorOptions(listOf("," to "Comma (,)", "." to "Period (.)")).joinToString { it.second })
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — DisplayScreen (stateless)
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "DisplayScreen - Light")
@Composable
private fun DisplayScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DisplayScreen(state = DisplayState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "DisplayScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DisplayScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        DisplayScreen(state = DisplayState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "DisplayScreen - 2x", fontScale = 2.0f)
@Composable
private fun DisplayScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DisplayScreen(state = DisplayState(), onEvent = {}, navController = rememberNavController())
    }
}
