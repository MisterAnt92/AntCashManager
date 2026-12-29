package com.antcashmanager.domain.usecase.realBalance

import com.antcashmanager.domain.model.RealBalanceEntry
import com.antcashmanager.domain.repository.RealBalanceRepository
import com.antcashmanager.domain.usecase.base.NoParamsObservableUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

/** Streams the most recently entered real-balance entry, or `null` if none exists yet. */
public class GetLatestRealBalanceUseCase(
    private val repository: RealBalanceRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsObservableUseCase<RealBalanceEntry?>(dispatcher) {

    override fun execute(params: Unit): Flow<RealBalanceEntry?> = repository.getLatest()
}
