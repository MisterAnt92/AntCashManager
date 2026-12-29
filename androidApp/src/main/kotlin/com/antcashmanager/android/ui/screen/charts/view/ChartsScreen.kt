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

/**
 * Route: binds [ChartsViewModel] from Koin, keeps the app locale in sync and forwards state to [ChartsScreen].
 * Glue only, no UI of its own.
 */
@Composable
fun ChartsRoute() {
    Logger.d(tag = "ChartsScreen") { "Displaying ChartsScreen" }
    val viewModel: ChartsViewModel = koinViewModel()
    val appLocale = LocalLocale.current
    LaunchedEffect(appLocale) {
        viewModel.emitEvent(ChartEvent.UpdateLocaleEvent(appLocale.toLanguageTag()))
    }
    val state by viewModel.state.collectAsStateWithLifecycle()

    ChartsScreen(state = state, onEvent = viewModel::emitEvent)
}

/** Stateless charts screen: all data comes from [state], all actions go to [onEvent]. */

@Composable
internal fun ChartsScreen(
    state: ChartsState,
    onEvent: (ChartEvent) -> Unit,
) {
    ChartsContent(
        chartData = state.chartData,
        dateRange = state.dateRange,
        initialPresetIndex = state.selectedPresetIndex,
        zoomEnabled = state.chartsZoomEnabled,
        chartsCardOrderRaw = state.chartsCardOrder,
        errorState = state.errorState,
        isLoading = state.isLoading,
        onDateRangeChanged = { from, to -> onEvent(ChartEvent.SetDateRangeEvent(from, to)) },
        onPresetSelected = { presetIndex -> onEvent(ChartEvent.SetPresetRangeEvent(presetIndex)) },
        selectedChartDetails = state.selectedChartDetails,
        onEvent = onEvent,
    )
}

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

// SECTIONS

internal data class SummaryCardState(
    val label: String,
    val amount: Double,
    val containerColor: Color,
    val contentColor: Color,
    val fmt: CurrencyFormat,
    val isBalance: Boolean = false,
    val includesIncome: Boolean = true,
)
