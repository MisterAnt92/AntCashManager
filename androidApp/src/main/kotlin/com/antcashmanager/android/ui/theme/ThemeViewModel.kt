package com.antcashmanager.android.ui.theme

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.domain.model.AppTheme
import com.antcashmanager.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel che centralizza l'accesso alle preferenze di tema e accessibilità.
 * Espone gli state necessari per impostare il tema dell'app e fornisce
 * metodi per aggiornare la preferenza di tema.
 */
class ThemeViewModel(
    private val settingsRepository: SettingsRepository,
) : AndroidBaseViewModel<ThemeEvent, ThemeState>(ThemeState()) {
    override val state: StateFlow<ThemeState> =
        combine(
            settingsRepository.getTheme(),
            settingsRepository.getHighContrast(),
            settingsRepository.getLargeText(),
            settingsRepository.getReduceMotion(),
        ) { theme, highContrast, largeText, reduceMotion ->
            ThemeState(
                appTheme = theme,
                highContrast = highContrast,
                largeText = largeText,
                reduceMotion = reduceMotion,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(ThemeConstants.SHARING_TIMEOUT),
            ThemeState(),
        )

    override fun handleEvent(event: ThemeEvent) {
        logDebug("Event: $event")
        when (event) {
            is ThemeEvent.SetThemeEvent -> setTheme(event.theme)
            is ThemeEvent.RetryLastOperationEvent -> logInfo("Retry requested")
        }
    }

    private fun setTheme(theme: AppTheme) =
        updatePreference("Setting app theme: $theme") {
            settingsRepository.setTheme(theme)
        }

    private fun updatePreference(
        logMsg: String,
        action: suspend () -> Unit,
    ) {
        logDebug(logMsg)
        viewModelScope.launch { action() }
    }
}
