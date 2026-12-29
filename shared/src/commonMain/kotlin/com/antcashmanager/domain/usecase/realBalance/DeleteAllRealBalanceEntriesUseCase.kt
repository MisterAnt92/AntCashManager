package com.antcashmanager.domain.usecase.realBalance

import com.antcashmanager.domain.repository.RealBalanceRepository
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Deletes the entire real-balance history, used by "delete all data". */
public class DeleteAllRealBalanceEntriesUseCase(
    private val repository: RealBalanceRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<Unit>(dispatcher) {

    override suspend fun execute(params: Unit) {
        repository.deleteAll()
    }
}
