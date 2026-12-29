package com.antcashmanager.android.util

import androidx.compose.runtime.Composable
import com.antcashmanager.compose.locals.LocalAmountsMasked
import com.antcashmanager.compose.locals.LocalCurrencyFormat

/**
 * Formatta [amount] come valore assoluto (nessun segno +/-), applicando il mascheramento se [masked].
 * Usato per saldi/importi che non indicano entrata/uscita (es. BalanceText, CompactMoneyText).
 */
@Composable
fun formatMoneyDisplay(
    amount: Double,
    masked: Boolean = false,
): String {
    val formatted = formatAmountWithNegative(amount, LocalCurrencyFormat.current)
    return if (masked) maskDigits(formatted) else formatted
}

/**
 * Formatta [amount] con segno +/- in base al valore, applicando il mascheramento se [masked].
 * Usato per importi di transazione (TransactionAmountText).
 */
@Composable
fun formatTransactionAmountDisplay(
    amount: Double,
    masked: Boolean = LocalAmountsMasked.current,
): String {
    val formatted = formatTransactionAmount(amount, LocalCurrencyFormat.current)
    return if (masked) maskDigits(formatted) else formatted
}
