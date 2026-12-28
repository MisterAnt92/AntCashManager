package com.antcashmanager.android.ui.mapper

import androidx.annotation.StringRes
import com.antcashmanager.android.R
import com.antcashmanager.domain.model.TransactionType

/** Single place that maps [TransactionType] to its UI representation. */
@StringRes
fun TransactionType.labelRes(): Int =
    when (this) {
        TransactionType.INCOME -> R.string.transaction_type_income
        TransactionType.EXPENSE -> R.string.transaction_type_expense
    }

fun TransactionType.emoji(): String =
    when (this) {
        TransactionType.INCOME -> "💰"
        TransactionType.EXPENSE -> "💸"
    }
