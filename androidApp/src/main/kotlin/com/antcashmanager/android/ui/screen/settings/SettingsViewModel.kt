package com.antcashmanager.android.ui.screen.settings

import android.os.Bundle
import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsConstants.Params
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.domain.usecase.widget.NotifyWidgetsTransactionsChangedUseCase
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.domain.model.AppLanguage
import com.antcashmanager.domain.model.AppTheme
import com.antcashmanager.domain.model.TransactionDisplayType
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.usecase.feedback.SendFeedbackEmailUseCase
import com.antcashmanager.domain.usecase.profile.GetProfilesUseCase
import com.antcashmanager.domain.usecase.profile.ObserveActiveProfileIdUseCase
import com.antcashmanager.domain.usecase.settings.ImportDebugDataUseCase
import com.antcashmanager.domain.usecase.settings.provider.SettingsUseCasesProvider
import com.antcashmanager.domain.usecase.transaction.DeleteAllTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.InsertTransactionUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsUseCases: SettingsUseCasesProvider,
    private val settingsRepository: SettingsRepository,
    private val notifyWidgetsTransactionsChangedUseCase: NotifyWidgetsTransactionsChangedUseCase,
    private val sendFeedbackEmailUseCase: SendFeedbackEmailUseCase,
    private val importDebugDataUseCase: ImportDebugDataUseCase,
    private val getProfilesUseCase: GetProfilesUseCase,
    private val observeActiveProfileIdUseCase: ObserveActiveProfileIdUseCase,
    private val analyticsManager: AnalyticsManager,
) : AndroidBaseViewModel<SettingEvent, SettingsState>(SettingsState()) {
    // Convenience properties for readability (delegate to provider)
    private val getThemeUseCase get() = settingsUseCases.getTheme
    private val setThemeUseCase get() = settingsUseCases.setTheme
    private val getLanguageUseCase get() = settingsUseCases.getLanguage
    private val setLanguageUseCase get() = settingsUseCases.setLanguage
    private val getShowChartsUseCase get() = settingsUseCases.getShowCharts
    private val setShowChartsUseCase get() = settingsUseCases.setShowCharts
    private val getHighContrastUseCase get() = settingsUseCases.getHighContrast
    private val setHighContrastUseCase get() = settingsUseCases.setHighContrast
    private val getLargeTextUseCase get() = settingsUseCases.getLargeText
    private val setLargeTextUseCase get() = settingsUseCases.setLargeText
    private val getReduceMotionUseCase get() = settingsUseCases.getReduceMotion
    private val setReduceMotionUseCase get() = settingsUseCases.setReduceMotion
    private val getCurrencySymbolUseCase get() = settingsUseCases.getCurrencySymbol
    private val setCurrencySymbolUseCase get() = settingsUseCases.setCurrencySymbol
    private val getDecimalDigitsUseCase get() = settingsUseCases.getDecimalDigits
    private val setDecimalDigitsUseCase get() = settingsUseCases.setDecimalDigits
    private val getDecimalSeparatorUseCase get() = settingsUseCases.getDecimalSeparator
    private val setDecimalSeparatorUseCase get() = settingsUseCases.setDecimalSeparator
    private val getThousandsSeparatorUseCase get() = settingsUseCases.getThousandsSeparator
    private val setThousandsSeparatorUseCase get() = settingsUseCases.setThousandsSeparator
    private val getShowTransactionNotesUseCase get() = settingsUseCases.getShowTransactionNotes
    private val getTransactionDisplayTypeUseCase get() = settingsUseCases.getTransactionDisplayType
    private val setTransactionDisplayTypeUseCase get() = settingsUseCases.setTransactionDisplayType
    private val setTutorialCompletedUseCase get() = settingsUseCases.setTutorialCompleted
    private val resetAllPreferencesUseCase get() = settingsUseCases.resetAllPreferences

    private var setThemeJob: Job? = null
    private var setLanguageJob: Job? = null

    // FIX 2: Track when language is changing to coordinate with exit dialog timing
    // When language changes, the WithAppLocale recomposition creates a new LocalContext
    // This flag allows AppExitConfirmationDialog to increase its delay from 300ms to 500ms
    // to ensure the new context is fully established before Activity.finish() is called
    private val _isLanguageChanging = MutableStateFlow(false)

    override fun handleEvent(event: SettingEvent) {
        logDebug("Event: $event")
        when (event) {
            is SettingEvent.SetThemeEvent -> setTheme(event.theme)
            is SettingEvent.SetLanguageEvent -> setLanguage(event.language)
            is SettingEvent.SetShowChartsEvent -> setShowCharts(event.show)
            is SettingEvent.SetHighContrastEvent -> setHighContrast(event.enabled)
            is SettingEvent.SetLargeTextEvent -> setLargeText(event.enabled)
            is SettingEvent.SetReduceMotionEvent -> setReduceMotion(event.enabled)
            is SettingEvent.SetCurrencySymbolEvent -> setCurrencySymbol(event.symbol)
            is SettingEvent.SetDecimalDigitsEvent -> setDecimalDigits(event.digits)
            is SettingEvent.SetDecimalSeparatorEvent -> setDecimalSeparator(event.separator)
            is SettingEvent.SetThousandsSeparatorEvent -> setThousandsSeparator(event.separator)
            is SettingEvent.SetTransactionDisplayTypeEvent -> setTransactionDisplayType(event.displayType)
            is SettingEvent.SetTutorialCompletedEvent -> setIsTutorialCompleted(event.completed)
            is SettingEvent.ResetAllPreferencesEvent -> resetAllPreferences()
            SettingEvent.ImportDebugDataEvent -> importDebugData()
            is SettingEvent.SendFeedbackEmailEvent -> sendFeedbackEmail(event.emailBody)
            is SettingEvent.RetryLastOperationEvent -> logInfo("Retry requested")
            is SettingEvent.SetAnalyticsConsentEvent -> setAnalyticsConsent(event.granted)
            is SettingEvent.SubmenuOpenedEvent -> analyticsManager.logEvent(
                Events.SETTINGS_SUBMENU_OPENED,
                Bundle().apply { putString(Params.SUBMENU, event.submenu) },
            )
            is SettingEvent.DialogDismissedEvent -> analyticsManager.logEvent(
                Events.SETTINGS_DIALOG_DISMISSED,
                Bundle().apply { putString(Params.DIALOG_TYPE, event.dialogType) },
            )
            is SettingEvent.FeedbackEmailOpenedEvent -> analyticsManager.logEvent(Events.FEEDBACK_EMAIL_SENT)
            is SettingEvent.PrivacyPolicyOpenedEvent -> analyticsManager.logEvent(Events.SETTINGS_PRIVACY_POLICY_OPENED)
            is SettingEvent.EasterEggOpenedEvent -> analyticsManager.logEvent(Events.EASTER_EGG_ANIMATION_OPENED)
            is SettingEvent.ThirdPartyLibsOpenedEvent -> analyticsManager.logEvent(Events.SETTINGS_THIRD_PARTY_LIBRARIES_OPENED)
        }
    }

    /**
     * Import debug data from asset `debug_initial_data.json`.
     * This runs only when the app is built in DEBUG. Uses the ImportDebugDataUseCase
     * to handle all the heavy lifting (Context, asset reading, transaction insertion).
     * Errors are logged and ignored to keep this safe for debug usage.
     */
    private fun importDebugData() {
        logDebug("Importing debug data via usecase")
        viewModelScope.launch {
            importDebugDataUseCase()
                .onSuccess { success ->
                    if (success) {
                        logDebug("Debug data imported successfully")
                    } else {
                        logWarn("Debug data import returned false (not DEBUG build?)")
                    }
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    logError("Error importing debug data: ${error.message}")
                }
        }
    }

    private val _activeProfileName = MutableStateFlow("")

    // Stato aggregato delle preferenze - combinare i flussi in gruppi
    private val _prefsState =
        combine(
            combine(
                getThemeUseCase()
                    .map {
                        val themeName = it.getOrNull() ?: SettingsConstant.DEFAULT_THEME.name
                        try {
                            AppTheme.valueOf(themeName)
                        } catch (_: Exception) {
                            SettingsConstant.DEFAULT_THEME
                        }
                    }.stateIn(
                        viewModelScope,
                        SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                        SettingsConstant.DEFAULT_THEME,
                    ),
                getLanguageUseCase()
                    .map {
                        val langName = it.getOrNull() ?: SettingsConstant.DEFAULT_LANGUAGE.name
                        try {
                            AppLanguage.valueOf(langName)
                        } catch (_: Exception) {
                            SettingsConstant.DEFAULT_LANGUAGE
                        }
                    }.stateIn(
                        viewModelScope,
                        SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                        SettingsConstant.DEFAULT_LANGUAGE,
                    ),
                getShowChartsUseCase().map { it.getOrDefault(SettingsConstant.DEFAULT_SHOW_CHARTS) }.stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                    SettingsConstant.DEFAULT_SHOW_CHARTS,
                ),
                getHighContrastUseCase().map { it.getOrDefault(SettingsConstant.DEFAULT_HIGH_CONTRAST) }.stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                    SettingsConstant.DEFAULT_HIGH_CONTRAST,
                ),
                getLargeTextUseCase().map { it.getOrDefault(SettingsConstant.DEFAULT_LARGE_TEXT) }.stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                    SettingsConstant.DEFAULT_LARGE_TEXT,
                ),
            ) { theme, language, showCharts, highContrast, largeText ->
                SettingsPreferences1(theme, language, showCharts, highContrast, largeText)
            },
            combine(
                getReduceMotionUseCase().map { it.getOrDefault(SettingsConstant.DEFAULT_REDUCE_MOTION) }.stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                    SettingsConstant.DEFAULT_REDUCE_MOTION,
                ),
                getCurrencySymbolUseCase().map { it.getOrDefault(SettingsConstant.DEFAULT_CURRENCY_SYMBOL) }.stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                    SettingsConstant.DEFAULT_CURRENCY_SYMBOL,
                ),
                getDecimalDigitsUseCase().map { it.getOrDefault(SettingsConstant.DEFAULT_DECIMAL_DIGITS) }.stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                    SettingsConstant.DEFAULT_DECIMAL_DIGITS,
                ),
                getDecimalSeparatorUseCase()
                    .map {
                        it.getOrDefault(
                            SettingsConstant.DEFAULT_DECIMAL_SEPARATOR,
                        )
                    }.stateIn(
                        viewModelScope,
                        SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                        SettingsConstant.DEFAULT_DECIMAL_SEPARATOR,
                    ),
                getThousandsSeparatorUseCase()
                    .map {
                        it.getOrDefault(
                            SettingsConstant.DEFAULT_THOUSANDS_SEPARATOR,
                        )
                    }.stateIn(
                        viewModelScope,
                        SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                        SettingsConstant.DEFAULT_THOUSANDS_SEPARATOR,
                    ),
            ) { reduceMotion, currencySymbol, decimalDigits, decimalSeparator, thousandsSeparator ->
                SettingsPreferences2(
                    reduceMotion,
                    currencySymbol,
                    decimalDigits,
                    decimalSeparator,
                    thousandsSeparator,
                )
            },
            getShowTransactionNotesUseCase()
                .map {
                    it.getOrDefault(
                        SettingsConstant.DEFAULT_SHOW_TRANSACTION_NOTES,
                    )
                }.stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                    SettingsConstant.DEFAULT_SHOW_TRANSACTION_NOTES,
                ),
            getTransactionDisplayTypeUseCase()
                .map {
                    val typeName = it.getOrNull() ?: SettingsConstant.DEFAULT_TRANSACTION_DISPLAY_TYPE.name
                    try {
                        TransactionDisplayType.valueOf(typeName)
                    } catch (
                        _: Exception,
                    ) {
                        SettingsConstant.DEFAULT_TRANSACTION_DISPLAY_TYPE
                    }
                }.stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
                    SettingsConstant.DEFAULT_TRANSACTION_DISPLAY_TYPE,
                ),
        ) { prefs1, prefs2, showTransactionNotes, transactionDisplayType ->
            SettingsPreferencesAll(prefs1, prefs2, showTransactionNotes, transactionDisplayType)
        }

    /** Consenso analytics: letto come sorgente separata e combinato nello state. */
    private val analyticsConsentFlow: Flow<Boolean?> = settingsRepository.getAnalyticsConsent()

    override val state: StateFlow<SettingsState> =
        combine(
            _prefsState,
            _activeProfileName,
            _isLanguageChanging,
            analyticsConsentFlow,
        ) { prefs, activeProfileName, isLanguageChanging, analyticsConsent ->
            SettingsState(
                theme = prefs.prefs1.theme,
                language = prefs.prefs1.language,
                showCharts = prefs.prefs1.showCharts,
                highContrast = prefs.prefs1.highContrast,
                largeText = prefs.prefs1.largeText,
                reduceMotion = prefs.prefs2.reduceMotion,
                currencySymbol = prefs.prefs2.currencySymbol,
                decimalDigits = prefs.prefs2.decimalDigits,
                decimalSeparator = prefs.prefs2.decimalSeparator,
                thousandsSeparator = prefs.prefs2.thousandsSeparator,
                showTransactionNotes = prefs.showTransactionNotes,
                transactionDisplayType = prefs.transactionDisplayType,
                activeProfileName = activeProfileName,
                isLanguageChanging = isLanguageChanging,
                analyticsConsent = analyticsConsent,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(SettingsConstant.SHARING_TIMEOUT),
            SettingsState(),
        )

    init {
        combine(
            getProfilesUseCase(),
            observeActiveProfileIdUseCase(),
        ) { profilesResult, activeIdResult ->
            val activeId = activeIdResult.getOrNull()
            profilesResult.getOrNull()?.firstOrNull { it.id == activeId }?.name ?: ""
        }.onEach { name ->
            _activeProfileName.value = name
        }.launchIn(viewModelScope)
    }


    /**
     * Funzione di utilità per loggare e lanciare l'azione in coroutine.
     */
    private fun updatePreference(
        logMsg: String,
        action: suspend () -> Any?,
    ) {
        logDebug(logMsg)
        viewModelScope.launch {
            try {
                val result = action()
                if (result is Result<*>) {
                    result.onFailure { error ->
                        if (error is CancellationException) throw error
                        logError("Preference update failed: ${error.message}", error)
                    }
                }
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                logError("Preference update failed: ${ex.message}", ex)
            }
        }
    }

    private fun setTheme(theme: AppTheme) {
        // Debounce: cancel previous job and schedule new one with 300ms delay
        setThemeJob?.cancel()
        setThemeJob =
            viewModelScope.launch {
                delay(300)
                analyticsManager.logEvent(Events.THEME_CHANGED, Bundle().apply { putString(Params.THEME, theme.name) })
                updatePreference(
                    logMsg = "Setting theme to: $theme",
                    action = { setThemeUseCase(theme.name) },
                )
            }
    }

    private fun setLanguage(language: AppLanguage) {
        // Debounce: cancel previous job and schedule new one with 300ms delay
        setLanguageJob?.cancel()
        // FIX 2: Set flag to indicate language is changing
        _isLanguageChanging.value = true
        setLanguageJob =
            viewModelScope.launch {
                delay(300)
                analyticsManager.logEvent(Events.LANGUAGE_CHANGED, Bundle().apply { putString(Params.SETTING, language.name) })
                updatePreference(
                    logMsg = "Setting language to: $language",
                    action = {
                        val result = setLanguageUseCase(language.name)
                        notifyWidgetsTransactionsChangedUseCase().getOrThrow()
                        result
                    },
                )
                // Wait a bit more for WithAppLocale recomposition to complete
                delay(100)
                // FIX 2: Clear flag after language change and recomposition complete
                _isLanguageChanging.value = false
            }
    }

    private fun setShowCharts(show: Boolean) =
        updatePreference(
            logMsg = "Setting show charts: $show",
            action = { setShowChartsUseCase(show) },
        )

    private fun setHighContrast(enabled: Boolean) {
        analyticsManager.logEvent(Events.SETTINGS_HIGH_CONTRAST_TOGGLED, Bundle().apply { putBoolean(Params.ENABLED, enabled) })
        updatePreference(
            logMsg = "Setting high contrast: $enabled",
            action = { setHighContrastUseCase(enabled) },
        )
    }

    private fun setLargeText(enabled: Boolean) {
        analyticsManager.logEvent(Events.SETTINGS_LARGE_TEXT_TOGGLED, Bundle().apply { putBoolean(Params.ENABLED, enabled) })
        updatePreference(
            logMsg = "Setting large text: $enabled",
            action = { setLargeTextUseCase(enabled) },
        )
    }

    private fun setReduceMotion(enabled: Boolean) {
        analyticsManager.logEvent(Events.SETTINGS_REDUCE_MOTION_TOGGLED, Bundle().apply { putBoolean(Params.ENABLED, enabled) })
        updatePreference(
            logMsg = "Setting reduce motion: $enabled",
            action = { setReduceMotionUseCase(enabled) },
        )
    }

    private fun setCurrencySymbol(symbol: String) {
        analyticsManager.logEvent(Events.CURRENCY_FORMAT_CHANGED)
        updatePreference(
            logMsg = "Setting currency symbol: $symbol",
            action = { setCurrencySymbolUseCase(symbol) },
        )
    }

    private fun setDecimalDigits(digits: Int) {
        analyticsManager.logEvent(Events.DECIMAL_DIGITS_CHANGED, Bundle().apply { putInt(Params.VALUE, digits) })
        updatePreference(
            logMsg = "Setting decimal digits: $digits",
            action = { setDecimalDigitsUseCase(digits) },
        )
    }

    private fun setDecimalSeparator(separator: String) {
        analyticsManager.logEvent(Events.DECIMAL_SEPARATOR_CHANGED)
        updatePreference(
            logMsg = "Setting decimal separator: $separator",
            action = { setDecimalSeparatorUseCase(separator) },
        )
    }

    private fun setThousandsSeparator(separator: String) {
        analyticsManager.logEvent(Events.THOUSANDS_SEPARATOR_CHANGED)
        updatePreference(
            logMsg = "Setting thousands separator: $separator",
            action = { setThousandsSeparatorUseCase(separator) },
        )
    }

    private fun setTransactionDisplayType(displayType: TransactionDisplayType) {
        analyticsManager.logEvent(Events.TRANSACTION_DISPLAY_TYPE_CHANGED, Bundle().apply { putString(Params.TYPE, displayType.name) })
        updatePreference(
            logMsg = "Setting transaction display type: $displayType",
            action = { setTransactionDisplayTypeUseCase(displayType.name) },
        )
    }

    private fun setIsTutorialCompleted(completed: Boolean) =
        updatePreference(
            logMsg = "Setting tutorial completed: $completed",
            action = { setTutorialCompletedUseCase(completed) },
        )

    private fun setAnalyticsConsent(granted: Boolean) {
        viewModelScope.launch {
            logDebug("Setting analytics consent: $granted")
            settingsRepository.setAnalyticsConsent(granted)
        }
    }

    private fun resetAllPreferences() {
        analyticsManager.logEvent(Events.RESET_PREFERENCES_CONFIRMED)
        updatePreference(
            logMsg = "Resetting all preferences",
            action = {
                val result = resetAllPreferencesUseCase()
                notifyWidgetsTransactionsChangedUseCase().getOrThrow()
                result
            },
        )
    }

    private fun sendFeedbackEmail(emailBody: String) {
        viewModelScope.launch {
            sendFeedbackEmailUseCase(SendFeedbackEmailUseCase.Params(emailBody))
                .onSuccess {
                    if (it) {
                        logDebug("Feedback email intent launched successfully")
                    } else {
                        logWarn("No email app available to send feedback")
                    }
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    logError("Error sending feedback email: ${error.message}")
                }
        }
    }
}

// Data class di supporto per il combine dei preferenze
private data class SettingsPreferences1(
    val theme: AppTheme,
    val language: AppLanguage,
    val showCharts: Boolean,
    val highContrast: Boolean,
    val largeText: Boolean,
)

private data class SettingsPreferences2(
    val reduceMotion: Boolean,
    val currencySymbol: String,
    val decimalDigits: Int,
    val decimalSeparator: String,
    val thousandsSeparator: String,
)

private data class SettingsPreferencesAll(
    val prefs1: SettingsPreferences1,
    val prefs2: SettingsPreferences2,
    val showTransactionNotes: Boolean,
    val transactionDisplayType: TransactionDisplayType,
)
