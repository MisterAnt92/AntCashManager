package com.antcashmanager.domain.usecase.category

import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.OrphanCategory
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.usecase.base.UseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Trova le categorie "orfane": nomi di categoria usati da una o più transazioni ma assenti
 * dall'elenco categorie attuale (es. dopo una rinomina/eliminazione avvenuta prima
 * dell'introduzione di [com.antcashmanager.domain.usecase.transaction.SyncTransactionCategoriesUseCase],
 * o importata da un vecchio backup). Puro calcolo in memoria, nessuna repository: riceve
 * transazioni e categorie già caricate, come [com.antcashmanager.domain.usecase.transaction.FilterTransactionsUseCase].
 */
public class FindOrphanCategoriesUseCase(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : UseCase<FindOrphanCategoriesUseCase.Params, List<OrphanCategory>>(dispatcher) {
    public data class Params(
        val transactions: List<Transaction>,
        val categories: List<Category>,
    )

    override suspend fun execute(params: Params): List<OrphanCategory> {
        val existingKeys =
            params.categories.mapTo(mutableSetOf()) { category ->
                categoryKey(category.name, category.type)
            }

        return params.transactions
            .asSequence()
            .filter { transaction -> categoryKey(transaction.category, transaction.type.name) !in existingKeys }
            .groupBy { transaction -> transaction.category to transaction.type.name }
            .map { (nameAndType, transactions) ->
                OrphanCategory(
                    name = nameAndType.first,
                    type = nameAndType.second,
                    transactionCount = transactions.size,
                )
            }.sortedByDescending { it.transactionCount }
    }

    private fun categoryKey(
        name: String,
        type: String,
    ): String = "$name|$type"
}
