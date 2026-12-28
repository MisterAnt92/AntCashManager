package com.antcashmanager.domain.usecase.category

import com.antcashmanager.domain.model.missingDefaultCategories
import com.antcashmanager.domain.repository.CategoryRepository

/**
 * Inserisce nel profilo attivo le predefinite mancanti e restituisce quante ne ha ricreate.
 * Condivisa da avvio app ([EnsureDefaultCategoriesUseCase]) e ripristino manuale
 * ([RestoreDefaultCategoriesUseCase]).
 */
internal suspend fun restoreMissingDefaults(categoryRepository: CategoryRepository): Int {
    val missing = missingDefaultCategories(categoryRepository.getStoredCategories())
    missing.forEach { categoryRepository.insertCategory(it) }
    return missing.size
}
