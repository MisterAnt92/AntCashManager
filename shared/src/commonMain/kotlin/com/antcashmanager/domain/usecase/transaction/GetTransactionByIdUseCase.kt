package com.antcashmanager.domain.usecase.transaction

import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.usecase.base.UseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Recupera una singola transazione tramite il suo identificativo; restituisce `null` se non esiste.
 */
public class GetTransactionByIdUseCase(
    private val transactionRepository: TransactionRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : UseCase<Long, Transaction?>(dispatcher) {
    override suspend fun execute(params: Long): Transaction? = transactionRepository.getTransactionById(params)
}
