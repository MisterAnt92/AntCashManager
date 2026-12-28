package com.antcashmanager.android.ui.screen.home.transactionDetail

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.usecase.transaction.ShareTransactionUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel per il Transaction Details Dialog.
 * Formatta il testo di condivisione tramite use case e lo pubblica nello state in
 * [TransactionDetailsState.pendingShareText]. Non riceve `Context`: l'intent di condivisione
 * è avviato dalla dialog.
 */
class TransactionDetailsViewModel(
    private val shareTransactionUseCase: ShareTransactionUseCase,
    private val analyticsManager: AnalyticsManager,
) : AndroidBaseViewModel<TransactionDetailsEvent, TransactionDetailsState>(TransactionDetailsState()) {
    override fun handleEvent(event: TransactionDetailsEvent) {
        logDebug("Event: $event")
        when (event) {
            is TransactionDetailsEvent.ShareTransactionEvent -> {
                analyticsManager.logEvent("transaction_shared")
                shareTransaction(event.transaction)
            }
            TransactionDetailsEvent.RetryLastOperationEvent -> logInfo("Retry requested")
            TransactionDetailsEvent.ShareTextConsumedEvent -> _state.update { it.copy(pendingShareText = null) }
        }
    }

    private fun shareTransaction(transaction: Transaction) {
        viewModelScope.launch {
            shareTransactionUseCase(
                ShareTransactionUseCase.Params(transaction),
            ).onSuccess { shareText ->
                _state.update { it.copy(pendingShareText = shareText) }
            }.onFailure { error ->
                if (error is CancellationException) throw error
                logError("Failed to format share text", error)
            }
        }
    }
}
