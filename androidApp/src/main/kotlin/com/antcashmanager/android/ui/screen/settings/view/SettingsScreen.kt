package com.antcashmanager.android.ui.screen.settings.view

import com.antcashmanager.android.ui.screen.settings.SettingsState
import android.content.res.Configuration
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MotionPhotosOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import co.touchlab.kermit.Logger
import com.antcashmanager.android.BuildConfig
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.AppRoute
import com.antcashmanager.android.navigation.LocalScreenHeaderConfigCallback
import com.antcashmanager.android.navigation.ScreenHeaderConfig
import com.antcashmanager.compose.motion.AntEasterEggAnimation
import com.antcashmanager.compose.surfaces.AppCard
import com.antcashmanager.compose.surfaces.AppCardSectionHeader
import com.antcashmanager.compose.foundation.AppSwitch
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.android.ui.screen.settings.SettingEvent
import com.antcashmanager.android.ui.screen.settings.SettingsViewModel
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.AppLanguage
import com.antcashmanager.domain.model.AppTheme
import com.antcashmanager.domain.model.CurrencyFormat
import org.koin.androidx.compose.koinViewModel

/**
 * Route: binds [SettingsViewModel] from Koin and forwards state to [SettingsScreen].
 * Glue only, no UI of its own.
 */

@Composable
fun SettingsRoute(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    Logger.d(tag = "SettingsScreen") { "Displaying SettingsScreen" }
    val viewModel: SettingsViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    SettingsScreen(
        state = state,
        onEvent = viewModel::emitEvent,
        navController = navController,
        modifier = modifier,
    )
}

/** Stateless settings screen: all data comes from [state], all actions go to [onEvent]. */
@Composable
internal fun SettingsScreen(
    state: SettingsState,
    onEvent: (SettingEvent) -> Unit,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val noEmailAppInstalledMessage = stringResource(R.string.no_email_app_installed)

    SettingsContent(
        currentTheme = state.theme,
        onThemeSelected = { onEvent(SettingEvent.SetThemeEvent(it)) },
        currentLanguage = state.language,
        onLanguageSelected = { onEvent(SettingEvent.SetLanguageEvent(it)) },
        versionName = BuildConfig.VERSION_NAME,
        showCharts = state.showCharts,
        onShowChartsChanged = { onEvent(SettingEvent.SetShowChartsEvent(it)) },
        highContrast = state.highContrast,
        onHighContrastChanged = { onEvent(SettingEvent.SetHighContrastEvent(it)) },
        largeText = state.largeText,
        onLargeTextChanged = { onEvent(SettingEvent.SetLargeTextEvent(it)) },
        reduceMotion = state.reduceMotion,
        onReduceMotionChanged = { onEvent(SettingEvent.SetReduceMotionEvent(it)) },
        currencySymbol = state.currencySymbol,
        onCurrencySymbolSelected = { onEvent(SettingEvent.SetCurrencySymbolEvent(it)) },
        decimalDigits = state.decimalDigits,
        onDecimalDigitsSelected = { onEvent(SettingEvent.SetDecimalDigitsEvent(it)) },
        decimalSeparator = state.decimalSeparator,
        onDecimalSeparatorSelected = { onEvent(SettingEvent.SetDecimalSeparatorEvent(it)) },
        thousandsSeparator = state.thousandsSeparator,
        onThousandsSeparatorSelected = { onEvent(SettingEvent.SetThousandsSeparatorEvent(it)) },
        activeProfileName = state.activeProfileName,
        analyticsConsent = state.analyticsConsent,
        onAnalyticsConsentChanged = { onEvent(SettingEvent.SetAnalyticsConsentEvent(it)) },
        onImportDebugData = { onEvent(SettingEvent.ImportDebugDataEvent) },
        onSendFeedbackEmail = { emailBody ->
            onEvent(SettingEvent.SendFeedbackEmailEvent(emailBody))
        },
        onEvent = onEvent,
        navController = navController,
        modifier = modifier,
    )
}

@Preview(showBackground = true, name = "SettingsScreen - Light")
@Composable
private fun SettingsScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SettingsScreen(state = SettingsState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "SettingsScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SettingsScreen(state = SettingsState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "SettingsScreen - 2x", fontScale = 2.0f)
@Composable
private fun SettingsScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SettingsScreen(state = SettingsState(), onEvent = {}, navController = rememberNavController())
    }
}
