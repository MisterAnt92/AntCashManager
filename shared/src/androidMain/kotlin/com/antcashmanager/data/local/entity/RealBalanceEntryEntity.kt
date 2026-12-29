package com.antcashmanager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.antcashmanager.domain.model.RealBalanceEntry

@Entity(tableName = "real_balance_entries")
public data class RealBalanceEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val note: String? = null,
    val createdAt: Long,
) {
    public fun toDomain(): RealBalanceEntry = RealBalanceEntry(id, amount, note, createdAt)
}

public fun RealBalanceEntry.toEntity(): RealBalanceEntryEntity =
    RealBalanceEntryEntity(id, amount, note, createdAt)
