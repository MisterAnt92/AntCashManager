package com.antcashmanager.android.ui.screen.home.totalAmount

import com.antcashmanager.architecture.UIEvent

/** Events emitted by the Total Amount (Saldo Reale) screen. */
sealed class TotalAmountEvent : UIEvent() {
    data class UpdateRealBalanceInputEvent(val value: String) : TotalAmountEvent()

    data object SaveRealBalanceEvent : TotalAmountEvent()

    data class SetShowRealBalanceCardEvent(val show: Boolean) : TotalAmountEvent()

    data object DismissSaveResultEvent : TotalAmountEvent()

    data object ScreenOpenedEvent : TotalAmountEvent()
}
