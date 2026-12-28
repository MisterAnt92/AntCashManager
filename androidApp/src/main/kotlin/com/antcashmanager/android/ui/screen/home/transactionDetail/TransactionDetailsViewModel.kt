package com.antcashmanager.android.ui.screen.home.transactionDetail

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.usecase.ShareTransactionUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 * ViewModel per il Transaction Details Dialog.
 * Formatta il testo di condivisione tramite use case e lo pubblica su [shareText] (effetto
 * one-shot). Non riceve `Context`: l'intent di condivisione è avviato dalla dialog.
 */
class TransactionDetailsViewModel(
    private val shareTransactionUseCase: ShareTransactionUseCase,
) : AndroidBaseViewModel<TransactionDetailsEvent, TransactionDetailsState>(TransactionDetailsState()) {
    private val _shareText = MutableSharedFlow<String>(extraBufferCapacity = 1)

    /** Testi pronti per la condivisione, emessi una volta per richiesta. */
    val shareText: SharedFlow<String> = _shareText.asSharedFlow()

    override fun handleEvent(event: TransactionDetailsEvent) {
        logDebug("Event: $event")
        when (event) {
            is TransactionDetailsEvent.ShareTransactionEvent -> shareTransaction(event.transaction)
            TransactionDetailsEvent.RetryLastOperationEvent -> logInfo("Retry requested")
        }
    }

    private fun shareTransaction(transaction: Transaction) {
        viewModelScope.launch {
            shareTransactionUseCase(
                ShareTransactionUseCase.Params(transaction),
            ).onSuccess { shareText ->
                _shareText.tryEmit(shareText)
            }.onFailure { error ->
                if (error is CancellationException) throw error
                logError("Failed to format share text", error)
            }
        }
    }
}
