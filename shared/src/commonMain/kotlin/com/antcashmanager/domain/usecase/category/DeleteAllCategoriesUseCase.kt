package com.antcashmanager.domain.usecase.category

import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Cancella tutte le categorie. Usato dal reset dei dati, dopo la cancellazione delle transazioni. */
public class DeleteAllCategoriesUseCase(
    private val categoryRepository: CategoryRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<Unit>(dispatcher) {
    override suspend fun execute(params: Unit): Unit = categoryRepository.deleteAllCategories()
}
