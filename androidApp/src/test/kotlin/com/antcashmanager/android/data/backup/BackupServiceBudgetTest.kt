package com.antcashmanager.android.data.backup

import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.CategoryBudget
import com.antcashmanager.domain.repository.CategoryBudgetRepository
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifica che i budget per categoria sopravvivano al round-trip backup/restore, risolti per
 * nome+tipo categoria invece che per `categoryId` (che Room rigenera ad ogni restore).
 */
class BackupServiceBudgetTest {
    private val transactionRepository: TransactionRepository = mockk(relaxed = true)
    private val categoryRepository: CategoryRepository = mockk()
    private val settingsRepository: SettingsRepository = mockk(relaxed = true)
    private val categoryBudgetRepository: CategoryBudgetRepository = mockk()

    private val categoriesFlow = MutableStateFlow<List<Category>>(emptyList())
    private val budgetsFlow = MutableStateFlow<List<CategoryBudget>>(emptyList())
    private var nextCategoryId = 100L

    private val backupService =
        BackupService(
            transactionRepository = transactionRepository,
            categoryRepository = categoryRepository,
            settingsRepository = settingsRepository,
            categoryBudgetRepository = categoryBudgetRepository,
        )

    private fun setUpFakes() {
        every { categoryRepository.getAllCategories() } returns categoriesFlow
        coEvery { categoryRepository.deleteAllCategories() } answers {
            categoriesFlow.update { list -> list.filter { it.isDefault } }
        }
        coEvery { categoryRepository.insertCategory(any()) } answers {
            val category = firstArg<Category>().copy(id = nextCategoryId++)
            categoriesFlow.update { it + category }
            category.id
        }

        every { categoryBudgetRepository.getBudgets() } returns budgetsFlow
        coEvery { categoryBudgetRepository.deleteAllBudgets() } answers {
            budgetsFlow.update { emptyList() }
        }
        coEvery { categoryBudgetRepository.setBudget(any()) } answers {
            budgetsFlow.update { it + firstArg<CategoryBudget>() }
        }

        every { transactionRepository.getAllTransactions() } returns flowOf(emptyList())
    }

    @Test
    fun restoreBackup_resolvesBudgetToNewCategoryId_whenCategoryNameMatches() =
        runTest {
            setUpFakes()
            val jsonString =
                """
                {
                  "version": 5,
                  "timestamp": 0,
                  "transactions": [],
                  "categories": [
                    {"id": 5, "name": "Cibo", "icon": "restaurant", "color": 123, "type": "EXPENSE",
                     "isDefault": false, "sortOrder": 0, "isHidden": false}
                  ],
                  "settings": null,
                  "budgets": [
                    {"categoryName": "Cibo", "categoryType": "EXPENSE", "monthlyLimit": 200.0}
                  ]
                }
                """.trimIndent()

            val result = backupService.restoreBackup(jsonString)

            assertTrue(result.isSuccess)
            val restoreResult = result.getOrThrow()
            assertEquals(1, restoreResult.categoriesRestored)
            assertEquals(1, restoreResult.budgetsRestored)

            val restoredBudget = budgetsFlow.value.single()
            // L'id ripristinato è quello nuovo generato da Room (100), non quello del backup (5):
            // conferma che la risoluzione avviene per nome+tipo categoria, non per categoryId.
            assertEquals(100L, restoredBudget.categoryId)
            assertEquals(200.0, restoredBudget.monthlyLimit, 0.0)
        }

    @Test
    fun restoreBackup_skipsBudget_whenCategoryNoLongerExists() =
        runTest {
            setUpFakes()
            val jsonString =
                """
                {
                  "version": 5,
                  "timestamp": 0,
                  "transactions": [],
                  "categories": [],
                  "settings": null,
                  "budgets": [
                    {"categoryName": "Categoria sparita", "categoryType": "EXPENSE", "monthlyLimit": 50.0}
                  ]
                }
                """.trimIndent()

            val result = backupService.restoreBackup(jsonString)

            assertTrue(result.isSuccess)
            assertEquals(0, result.getOrThrow().budgetsRestored)
            assertTrue(budgetsFlow.value.isEmpty())
        }
}
