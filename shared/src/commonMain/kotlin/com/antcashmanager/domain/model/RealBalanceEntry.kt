package com.antcashmanager.domain.model

/**
 * Historical entry of the user-entered "real balance" (actual money held), used to reconcile
 * against the app's computed total balance.
 */
public data class RealBalanceEntry(
    val id: Long = 0,
    val amount: Double,
    val note: String? = null,
    val createdAt: Long,
)
