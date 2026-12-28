package com.antcashmanager.domain.usecase.category

import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Ricrea all'avvio le categorie predefinite mancanti nel profilo attivo, anche se il profilo
 * ne ha già altre. Le predefinite nascoste o rinominate dall'utente non vengono duplicate.
 *
 * Va chiamata all'avvio, dopo ProfileManager.initialize().
 */
public class EnsureDefaultCategoriesUseCase(
    private val categoryRepository: CategoryRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<Unit>(dispatcher) {

    override suspend fun execute(params: Unit) {
        restoreMissingDefaults(categoryRepository)
    }
}
