package com.antcashmanager.domain.usecase.realBalance

import com.antcashmanager.domain.repository.RealBalanceRepository
import com.antcashmanager.domain.usecase.base.UseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Appends a new real-balance entry to the history. */
public class SetRealBalanceUseCase(
    private val repository: RealBalanceRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : UseCase<SetRealBalanceUseCase.Params, Unit>(dispatcher) {

    public data class Params(
        val amount: Double,
        val note: String? = null,
    )

    override suspend fun execute(params: Params) {
        repository.addEntry(amount = params.amount, note = params.note)
    }
}
