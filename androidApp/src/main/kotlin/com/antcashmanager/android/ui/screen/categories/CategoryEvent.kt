package com.antcashmanager.android.ui.screen.categories

import com.antcashmanager.architecture.UIEvent

import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.OrphanCategory

/**
 * UDF Pattern: Events for Categories screen.
 *
 * All user interactions and operations emit events that the ViewModel processes
 * to update the state. This decouples the UI layer from business logic and
 * provides a clear audit trail of all actions.
 */
sealed class CategoryEvent : UIEvent() {
    data class AddCategoryEvent(
        val name: String,
        val icon: String,
        val color: Long,
        val type: String = "EXPENSE",
    ) : CategoryEvent()

    data class UpdateCategoryEvent(
        val category: Category,
    ) : CategoryEvent()

    data class DeleteCategoryEvent(
        val category: Category,
    ) : CategoryEvent()

    data class SetCategoryHiddenEvent(
        val category: Category,
        val hidden: Boolean,
    ) : CategoryEvent()

    data class ReorderCategoriesEvent(
        val reordered: List<Category>,
    ) : CategoryEvent()

    data object RestoreDefaultCategoriesEvent : CategoryEvent()

    data class LogItemClickedEvent(
        val categoryName: String,
        val index: Int,
    ) : CategoryEvent()

    data object LogReorderOpenedEvent : CategoryEvent()

    data class SelectTabEvent(val index: Int) : CategoryEvent()

    /** Open (categoryId != null) or close (null) the BudgetEditDialog. */
    data class OpenBudgetDialogEvent(val categoryId: Long?) : CategoryEvent()

    /** Persist a new or updated budget (monthlyLimit > 0). */
    data class SetBudgetEvent(val categoryId: Long, val monthlyLimit: Double) : CategoryEvent()

    /** Remove an existing budget for the given category. */
    data class DeleteBudgetEvent(val categoryId: Long) : CategoryEvent()

    /** Open (orphan != null) or close (null) il dialog di riassegnazione categoria orfana. */
    data class ShowReassignOrphanCategoryEvent(val orphan: OrphanCategory?) : CategoryEvent()

    /** Riassegna tutte le transazioni dell'[orphan] alla [targetCategory]. */
    data class ReassignOrphanCategoryEvent(
        val orphan: OrphanCategory,
        val targetCategory: Category,
    ) : CategoryEvent()
}
