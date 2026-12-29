package com.antcashmanager.compose.locals

import androidx.compose.runtime.compositionLocalOf
import com.antcashmanager.domain.model.CurrencyFormat

/** CompositionLocal that provides the current [CurrencyFormat] to the entire composable tree. */
val LocalCurrencyFormat = compositionLocalOf { CurrencyFormat.DEFAULT }

/** CompositionLocal that indicates whether monetary amounts should be masked with asterisks. */
val LocalAmountsMasked = compositionLocalOf { false }
