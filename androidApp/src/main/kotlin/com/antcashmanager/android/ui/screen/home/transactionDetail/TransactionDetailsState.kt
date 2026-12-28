package com.antcashmanager.android.ui.screen.home.transactionDetail

import com.antcashmanager.architecture.ErrorState
import com.antcashmanager.architecture.UIState

data class TransactionDetailsState(
    override val isLoading: Boolean = false,
    val errorState: ErrorState = ErrorState(),
    /** Testo di condivisione pronto, da consumare con [TransactionDetailsEvent.ShareTextConsumedEvent]. */
    val pendingShareText: String? = null,
) : UIState()
