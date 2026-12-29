package com.antcashmanager.android.ui.screen.categories

import com.antcashmanager.architecture.ErrorState
import com.antcashmanager.architecture.UIState
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.CategoryBudget
import com.antcashmanager.domain.model.OrphanCategory

/**
 * Stato UI per la schermata delle categorie.
 *
 * [expenseCategories]/[incomeCategories] contengono solo le categorie visibili, ordinate per
 * [Category.sortOrder].
 *
 * UDF Pattern:
 * - state: CategoriesState (this)
 * - events: CategoryEvent (sealed class)
 * - viewModel: CategoriesViewModel (onEvent handler)
 */
data class CategoriesState(
    override val isLoading: Boolean = true,
    val categories: List<Category> = emptyList(),
    val expenseCategories: List<Category> = emptyList(),
    val incomeCategories: List<Category> = emptyList(),
    val defaultExpenseCategories: List<Category> = emptyList(),
    val customExpenseCategories: List<Category> = emptyList(),
    val defaultIncomeCategories: List<Category> = emptyList(),
    val customIncomeCategories: List<Category> = emptyList(),
    val selectedTabIndex: Int = 0,
    val errorState: ErrorState = ErrorState(),
    /** Budget keyed by categoryId. */
    val budgets: Map<Long, CategoryBudget> = emptyMap(),
    /** Category id currently being edited in BudgetEditDialog, null = dialog closed. */
    val editingBudgetCategoryId: Long? = null,
    /** Absolute expense total (positive) per category for the current period. */
    val categoryExpenseTotals: Map<Long, Double> = emptyMap(),
    /** Nomi di categoria usati da transazioni ma assenti dall'elenco categorie attuale. */
    val orphanCategories: List<OrphanCategory> = emptyList(),
    /** Categoria orfana attualmente in fase di riassegnazione, null = dialog chiuso. */
    val reassigningOrphan: OrphanCategory? = null,
) : UIState()
