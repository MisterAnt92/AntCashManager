package com.antcashmanager.android.ui.screen.home.totalAmount

/** Shared constants for the Total Amount (Saldo Reale) feature. */
object TotalAmountConstant {
    const val SHARING_TIMEOUT = 5_000L

    /** Below this absolute difference, Saldo Reale and Saldo Totale are treated as matching. */
    const val DIFFERENCE_EPSILON = 0.005

    /** Number of most recent history entries shown in the statistics section. */
    const val HISTORY_PREVIEW_COUNT = 5
}
