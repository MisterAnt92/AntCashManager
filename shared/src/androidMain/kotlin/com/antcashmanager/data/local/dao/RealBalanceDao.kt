package com.antcashmanager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.antcashmanager.data.local.entity.RealBalanceEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
public interface RealBalanceDao {
    @Query("SELECT * FROM real_balance_entries ORDER BY createdAt DESC LIMIT 1")
    public fun getLatest(): Flow<RealBalanceEntryEntity?>

    @Query("SELECT * FROM real_balance_entries ORDER BY createdAt DESC")
    public fun getHistory(): Flow<List<RealBalanceEntryEntity>>

    @Insert
    public suspend fun insert(entity: RealBalanceEntryEntity): Long

    @Query("DELETE FROM real_balance_entries")
    public suspend fun deleteAll()
}
