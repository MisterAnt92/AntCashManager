package com.antcashmanager.domain.usecase.realBalance

import com.antcashmanager.domain.model.RealBalanceEntry
import com.antcashmanager.domain.repository.RealBalanceRepository
import com.antcashmanager.domain.usecase.base.NoParamsObservableUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

/** Streams the full history of real-balance entries, most recent first. */
public class GetRealBalanceHistoryUseCase(
    private val repository: RealBalanceRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsObservableUseCase<List<RealBalanceEntry>>(dispatcher) {

    override fun execute(params: Unit): Flow<List<RealBalanceEntry>> = repository.getHistory()
}
