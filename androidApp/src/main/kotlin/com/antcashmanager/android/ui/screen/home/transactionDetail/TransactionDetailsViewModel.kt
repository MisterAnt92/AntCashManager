package com.antcashmanager.android.ui.screen.home.transactionDetail

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.usecase.ShareTransactionUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * ViewModel per il Transaction Details Dialog.
 * Formatta il testo di condivisione tramite use case. Non riceve `Context`:
 * l'intent di condivisione viene avviato dalla composable tramite [onShareText].
 */
class TransactionDetailsViewModel(
    private val shareTransactionUseCase: ShareTransactionUseCase,
) : AndroidBaseViewModel<TransactionDetailsEvent, TransactionDetailsState>(TransactionDetailsState()) {
    override fun handleEvent(event: TransactionDetailsEvent) {
        logDebug("Event: $event")
        when (event) {
            TransactionDetailsEvent.RetryLastOperationEvent -> logInfo("Retry requested")
        }
    }

    /**
     * Formatta la transazione e restituisce il testo alla composable, che avvia la condivisione.
     * @param transaction La transazione da condividere
     * @param onShareText Callback invocato con il testo formattato
     */
    fun shareTransaction(
        transaction: Transaction,
        onShareText: (String) -> Unit,
    ) {
        viewModelScope.launch {
            shareTransactionUseCase(
                ShareTransactionUseCase.Params(transaction),
            ).onSuccess { shareText ->
                onShareText(shareText)
            }.onFailure { error ->
                if (error is CancellationException) throw error
                logError("Failed to format share text", error)
            }
        }
    }
}
