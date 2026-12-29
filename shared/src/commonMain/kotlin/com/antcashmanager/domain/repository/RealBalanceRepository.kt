package com.antcashmanager.domain.repository

import com.antcashmanager.domain.model.RealBalanceEntry
import kotlinx.coroutines.flow.Flow

public interface RealBalanceRepository {
    public fun getLatest(): Flow<RealBalanceEntry?>

    public fun getHistory(): Flow<List<RealBalanceEntry>>

    public suspend fun addEntry(amount: Double, note: String? = null)

    public suspend fun deleteAll()
}
