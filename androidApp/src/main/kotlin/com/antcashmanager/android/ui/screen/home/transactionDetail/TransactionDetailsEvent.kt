package com.antcashmanager.android.ui.screen.home.transactionDetail

import com.antcashmanager.architecture.UIEvent

/**
 * UDF Pattern: Events for Transaction Details dialog.
 *
 * La condivisione non passa dagli eventi: è una chiamata diretta a
 * [TransactionDetailsViewModel.shareTransaction] perché richiede un callback.
 */
sealed class TransactionDetailsEvent : UIEvent() {
    data object RetryLastOperationEvent : TransactionDetailsEvent()
}
