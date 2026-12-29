package com.antcashmanager.android.ui.screen.functionalityPrompt

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Manages the one-time "discover the app functionality" prompt shown on first launch.
 *
 * On [FunctionalityPromptEvent.CheckPrompt]: checks whether the user already has transactions
 * (upgrade safeguard, inherited from the former tutorial). If they do, the prompt is silently
 * marked as seen. Otherwise, the dialog is shown.
 */
class FunctionalityPromptViewModel(
    private val setHasSeenFunctionalityPromptUseCase: SetSettingUseCase<Boolean>,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val analyticsManager: AnalyticsManager,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : AndroidBaseViewModel<FunctionalityPromptEvent, FunctionalityPromptState>(FunctionalityPromptState()) {

    override fun handleEvent(event: FunctionalityPromptEvent) {
        when (event) {
            FunctionalityPromptEvent.CheckPrompt -> checkPrompt()
            FunctionalityPromptEvent.Accept -> accept()
            FunctionalityPromptEvent.Dismiss -> dismiss()
        }
    }

    private fun checkPrompt() {
        viewModelScope.launch(dispatcher) {
            val hasTransactions = getTransactionsUseCase()
                .map { it.getOrElse { emptyList() } }
                .firstOrNull()
                ?.isNotEmpty() == true

            if (hasTransactions) {
                // Existing user upgrading from an older version — skip silently
                setHasSeenFunctionalityPromptUseCase(true)
                _state.update { it.copy(isResolved = true) }
                logDebug("CheckPrompt: existing user, marking seen without showing the prompt")
                return@launch
            }
            _state.update { it.copy(shouldShowPrompt = true) }
            analyticsManager.logEvent(Events.FUNCTIONALITY_PROMPT_SHOWN)
        }
    }

    private fun accept() {
        viewModelScope.launch(dispatcher) {
            analyticsManager.logEvent(Events.FUNCTIONALITY_PROMPT_ACCEPTED)
            setHasSeenFunctionalityPromptUseCase(true)
            _state.update { it.copy(shouldShowPrompt = false, isResolved = true) }
        }
    }

    private fun dismiss() {
        viewModelScope.launch(dispatcher) {
            analyticsManager.logEvent(Events.FUNCTIONALITY_PROMPT_DISMISSED)
            setHasSeenFunctionalityPromptUseCase(true)
            _state.update { it.copy(shouldShowPrompt = false, isResolved = true) }
        }
    }
}
