package com.antcashmanager.data.repository

import com.antcashmanager.data.local.dao.RealBalanceDao
import com.antcashmanager.data.local.entity.RealBalanceEntryEntity
import com.antcashmanager.data.local.entity.toEntity
import com.antcashmanager.domain.model.RealBalanceEntry
import com.antcashmanager.domain.repository.RealBalanceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

public class RealBalanceRepositoryImpl(
    private val dao: RealBalanceDao,
) : RealBalanceRepository {

    override fun getLatest(): Flow<RealBalanceEntry?> =
        dao.getLatest()
            .map { it?.toDomain() }
            .flowOn(Dispatchers.Default)

    override fun getHistory(): Flow<List<RealBalanceEntry>> =
        dao.getHistory()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.Default)

    override suspend fun addEntry(amount: Double, note: String?) {
        dao.insert(RealBalanceEntryEntity(amount = amount, note = note, createdAt = System.currentTimeMillis()))
    }

    override suspend fun deleteAll() {
        dao.deleteAll()
    }
}
