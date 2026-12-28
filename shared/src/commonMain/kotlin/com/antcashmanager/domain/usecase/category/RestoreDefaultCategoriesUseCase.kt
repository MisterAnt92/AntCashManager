package com.antcashmanager.domain.usecase.category

import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Ripristino manuale dal pulsante in Categorie: ricrea le predefinite mancanti nel profilo
 * attivo, con la stessa logica dell'avvio ([EnsureDefaultCategoriesUseCase]).
 */
public class RestoreDefaultCategoriesUseCase(
    private val categoryRepository: CategoryRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<Unit>(dispatcher) {

    override suspend fun execute(params: Unit) {
        restoreMissingDefaults(categoryRepository)
    }
}
