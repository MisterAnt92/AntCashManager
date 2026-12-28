package com.antcashmanager.android.ui.screen.home.transactionDetail

import com.antcashmanager.architecture.UIEvent
import com.antcashmanager.domain.model.Transaction

/**
 * UDF Pattern: Events for Transaction Details dialog.
 *
 * Gli eventi sono dati puri: la condivisione passa da [ShareTransactionEvent] e il testo
 * risultante esce dallo state in [TransactionDetailsState.pendingShareText].
 */
sealed class TransactionDetailsEvent : UIEvent() {
    data class ShareTransactionEvent(
        val transaction: Transaction,
    ) : TransactionDetailsEvent()

    data object RetryLastOperationEvent : TransactionDetailsEvent()

    /** La UI ha avviato la condivisione: azzera [TransactionDetailsState.pendingShareText]. */
    data object ShareTextConsumedEvent : TransactionDetailsEvent()
}
