package com.antcashmanager.android.ui.categories

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.ui.screen.categories.CategoriesViewModel
import com.antcashmanager.android.ui.screen.categories.CategoryEvent
import com.antcashmanager.domain.exception.CategoryException
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.usecase.category.DeleteCategoryBudgetUseCase
import com.antcashmanager.domain.usecase.category.DeleteCategoryUseCase
import com.antcashmanager.domain.usecase.category.FindOrphanCategoriesUseCase
import com.antcashmanager.domain.usecase.category.GetCategoryBudgetsUseCase
import com.antcashmanager.domain.usecase.category.SetCategoryBudgetUseCase
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.category.InsertCategoryUseCase
import com.antcashmanager.domain.usecase.category.RestoreDefaultCategoriesUseCase
import com.antcashmanager.domain.usecase.category.UpdateCategoryUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.SyncTransactionCategoriesUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoriesViewModelTest : BaseUnitTest() {
    private lateinit var getCategoriesUseCase: GetCategoriesUseCase
    private lateinit var insertCategoryUseCase: InsertCategoryUseCase
    private lateinit var updateCategoryUseCase: UpdateCategoryUseCase
    private lateinit var deleteCategoryUseCase: DeleteCategoryUseCase
    private lateinit var syncTransactionCategoriesUseCase: SyncTransactionCategoriesUseCase
    private lateinit var restoreDefaultCategoriesUseCase: RestoreDefaultCategoriesUseCase
    private lateinit var getCategoryBudgetsUseCase: GetCategoryBudgetsUseCase
    private lateinit var setCategoryBudgetUseCase: SetCategoryBudgetUseCase
    private lateinit var deleteCategoryBudgetUseCase: DeleteCategoryBudgetUseCase
    private lateinit var getTransactionsUseCase: GetTransactionsUseCase
    private lateinit var findOrphanCategoriesUseCase: FindOrphanCategoriesUseCase
    private lateinit var analyticsManager: AnalyticsManager

    @Before
    fun setup() {
        getCategoriesUseCase = mockk()
        insertCategoryUseCase = mockk()
        updateCategoryUseCase = mockk()
        deleteCategoryUseCase = mockk()
        syncTransactionCategoriesUseCase = mockk()
        restoreDefaultCategoriesUseCase = mockk(relaxed = true)
        getCategoryBudgetsUseCase = mockk()
        setCategoryBudgetUseCase = mockk()
        deleteCategoryBudgetUseCase = mockk()
        getTransactionsUseCase = mockk()
        findOrphanCategoriesUseCase = mockk()
        analyticsManager = mockk(relaxed = true)

        every { getCategoryBudgetsUseCase() } returns flowOf(Result.success(emptyList()))
        coEvery { setCategoryBudgetUseCase(any()) } returns Result.success(Unit)
        coEvery { deleteCategoryBudgetUseCase(any()) } returns Result.success(Unit)
        every { getTransactionsUseCase() } returns flowOf(Result.success(emptyList()))
        coEvery { findOrphanCategoriesUseCase(any()) } returns Result.success(emptyList())

        every { getCategoriesUseCase() } returns flowOf(Result.success(emptyList()))
        coEvery { insertCategoryUseCase(any()) } returns Result.success(1L)
        coEvery { updateCategoryUseCase(any()) } returns Result.success(Unit)
        coEvery { deleteCategoryUseCase(any()) } returns Result.success(Unit)
        coEvery { syncTransactionCategoriesUseCase(any()) } returns Result.success(Unit)
    }

    // ── HAPPY PATH ──────────────────────────────────────────────────────────

    @Test
    fun state_shouldHaveEmptyCategories_whenGetCategoriesUseCaseReturnsEmptyList() =
        runViewModelTest {
            val viewModel = buildViewModel()
            advanceUntilIdle()

            assertTrue(
                viewModel.state.value.categories
                    .isEmpty(),
            )
        }

    @Test
    fun addCategory_shouldInvokeInsertUseCase_whenAddingExpenseCategory() =
        runViewModelTest {
            val viewModel = buildViewModel()

            viewModel.emitEvent(CategoryEvent.AddCategoryEvent("Food", "category", 0xFFE57373, "EXPENSE"))
            advanceUntilIdle()

            coVerify(exactly = 1) {
                insertCategoryUseCase(match { it.name == "Food" && it.type == "EXPENSE" })
            }
        }

    @Test
    fun updateCategory_shouldInvokeUpdateUseCase_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()
            val category = Category(id = 1, name = "Food", icon = "category", color = 0xFFE57373)

            viewModel.emitEvent(CategoryEvent.UpdateCategoryEvent(category))
            advanceUntilIdle()

            coVerify(exactly = 1) { updateCategoryUseCase(category) }
        }

    @Test
    fun updateCategory_shouldNotSyncTransactions_whenCategoryNotFoundInCurrentState() =
        runViewModelTest {
            // Nessuna categoria caricata in stato: non è possibile risalire al nome precedente.
            val viewModel = buildViewModel()
            val category = Category(id = 1, name = "Food", icon = "category", color = 0xFFE57373)

            viewModel.emitEvent(CategoryEvent.UpdateCategoryEvent(category))
            advanceUntilIdle()

            coVerify(exactly = 0) { syncTransactionCategoriesUseCase(any()) }
        }

    @Test
    fun updateCategory_shouldSyncTransactionsWithOldName_whenCategoryIsRenamed() =
        runViewModelTest {
            val originalCategory =
                Category(
                    id = 6,
                    name = "Pranzi / Cenette fuori",
                    icon = "local_dining",
                    color = 0xFFE57373,
                    type = "EXPENSE",
                )
            every { getCategoriesUseCase() } returns flowOf(Result.success(listOf(originalCategory)))
            val viewModel = buildViewModel()
            advanceUntilIdle()

            val renamedCategory = originalCategory.copy(name = "Pranzi/Cene fuori")
            viewModel.emitEvent(CategoryEvent.UpdateCategoryEvent(renamedCategory))
            advanceUntilIdle()

            coVerify(exactly = 1) {
                syncTransactionCategoriesUseCase(
                    SyncTransactionCategoriesUseCase.Params(
                        "Pranzi / Cenette fuori",
                        renamedCategory,
                    ),
                )
            }
        }

    @Test
    fun updateCategory_shouldSyncTransactions_whenOnlyIconOrColorChanges() =
        runViewModelTest {
            // La sincronizzazione aggiorna anche icona/colore sulle transazioni esistenti,
            // non solo il nome, anche quando il nome resta invariato.
            val originalCategory =
                Category(id = 4, name = "Cibo", icon = "restaurant", color = 0xFFE57373)
            every { getCategoriesUseCase() } returns flowOf(Result.success(listOf(originalCategory)))
            val viewModel = buildViewModel()
            advanceUntilIdle()

            val recoloredCategory = originalCategory.copy(color = 0xFF00FF00)
            viewModel.emitEvent(CategoryEvent.UpdateCategoryEvent(recoloredCategory))
            advanceUntilIdle()

            coVerify(exactly = 1) {
                syncTransactionCategoriesUseCase(
                    SyncTransactionCategoriesUseCase.Params("Cibo", recoloredCategory),
                )
            }
        }

    @Test
    fun updateCategory_shouldNotBeLoading_whenSyncTransactionCategoriesUseCaseFails() =
        runViewModelTest {
            val originalCategory =
                Category(id = 6, name = "Old Name", icon = "local_dining", color = 0xFFE57373)
            every { getCategoriesUseCase() } returns flowOf(Result.success(listOf(originalCategory)))
            coEvery { syncTransactionCategoriesUseCase(any()) } returns
                Result.failure(IllegalStateException("sync failed"))
            val viewModel = buildViewModel()
            advanceUntilIdle()

            viewModel.emitEvent(CategoryEvent.UpdateCategoryEvent(originalCategory.copy(name = "New Name")))
            advanceUntilIdle()

            coVerify(exactly = 1) { syncTransactionCategoriesUseCase(any()) }
            assertEquals(false, viewModel.state.value.isLoading)
        }

    @Test
    fun deleteCategory_shouldInvokeDeleteUseCase_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()
            val category = Category(id = 1, name = "Food", icon = "category", color = 0xFFE57373)

            viewModel.emitEvent(CategoryEvent.DeleteCategoryEvent(category))
            advanceUntilIdle()

            coVerify(exactly = 1) { deleteCategoryUseCase(category) }
        }

    @Test
    fun state_shouldContainCategories_whenGetCategoriesUseCaseSucceeds() =
        runViewModelTest {
            val categories =
                listOf(
                    Category(
                        id = 1,
                        name = "Food",
                        icon = "category",
                        color = 0xFFE57373,
                        type = "EXPENSE",
                    ),
                    Category(
                        id = 2,
                        name = "Salary",
                        icon = "payments",
                        color = 0xFF81C784,
                        type = "INCOME",
                    ),
                )
            every { getCategoriesUseCase() } returns flowOf(Result.success(categories))
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertEquals(2, viewModel.state.value.categories.size)
            assertEquals(
                "Food",
                viewModel.state.value.categories[0]
                    .name,
            )
            assertEquals(
                "Salary",
                viewModel.state.value.categories[1]
                    .name,
            )
        }

    @Test
    fun state_shouldSplitExpenseAndIncomeCategories_whenLoadingCategories() =
        runViewModelTest {
            val categories =
                listOf(
                    Category(id = 1, name = "Rent", type = "EXPENSE", isDefault = true),
                    Category(id = 2, name = "Gym", type = "EXPENSE", isDefault = false, isHidden = true),
                    Category(id = 3, name = "Salary", type = "INCOME", isDefault = true),
                    Category(id = 4, name = "Refund", type = "INCOME", isDefault = false),
                )
            every { getCategoriesUseCase() } returns flowOf(Result.success(categories))
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertEquals(listOf("Rent"), viewModel.state.value.defaultExpenseCategories.map { it.name })
            assertEquals(listOf("Gym"), viewModel.state.value.customExpenseCategories.map { it.name })
            assertEquals(listOf("Salary"), viewModel.state.value.defaultIncomeCategories.map { it.name })
            assertEquals(listOf("Refund"), viewModel.state.value.customIncomeCategories.map { it.name })
        }

    @Test
    fun state_shouldFilterExpenseCategories_whenCategoriesContainMixedTypes() =
        runViewModelTest {
            val categories =
                listOf(
                    Category(
                        id = 1,
                        name = "Food",
                        icon = "category",
                        color = 0xFFE57373,
                        type = "EXPENSE",
                    ),
                    Category(
                        id = 2,
                        name = "Salary",
                        icon = "payments",
                        color = 0xFF81C784,
                        type = "INCOME",
                    ),
                )
            every { getCategoriesUseCase() } returns flowOf(Result.success(categories))
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertEquals(1, viewModel.state.value.expenseCategories.size)
            assertEquals(
                "Food",
                viewModel.state.value.expenseCategories
                    .first()
                    .name,
            )
        }

    @Test
    fun state_shouldFilterIncomeCategories_whenCategoriesContainMixedTypes() =
        runViewModelTest {
            val categories =
                listOf(
                    Category(
                        id = 1,
                        name = "Food",
                        icon = "category",
                        color = 0xFFE57373,
                        type = "EXPENSE",
                    ),
                    Category(
                        id = 2,
                        name = "Salary",
                        icon = "payments",
                        color = 0xFF81C784,
                        type = "INCOME",
                    ),
                )
            every { getCategoriesUseCase() } returns flowOf(Result.success(categories))
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertEquals(1, viewModel.state.value.incomeCategories.size)
            assertEquals(
                "Salary",
                viewModel.state.value.incomeCategories
                    .first()
                    .name,
            )
        }

    // ── BUDGET PROGRESS (categoryExpenseTotals) ─────────────────────────────

    private fun expenseTransaction(category: String, amount: Double) =
        Transaction(
            title = "x",
            amount = amount,
            category = category,
            type = TransactionType.EXPENSE,
            timestamp = System.currentTimeMillis(),
            paymentType = PaymentType.CASH,
        )

    @Test
    fun state_shouldSumCurrentMonthExpenses_perCategory_forBudgetProgress() =
        runViewModelTest {
            val food = Category(id = 1, name = "Cibo", type = "EXPENSE")
            every { getCategoriesUseCase() } returns flowOf(Result.success(listOf(food)))
            every { getTransactionsUseCase() } returns
                flowOf(
                    Result.success(
                        listOf(
                            expenseTransaction("Cibo", -10.0),
                            expenseTransaction("Cibo", -15.0),
                        ),
                    ),
                )
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertEquals(25.0, viewModel.state.value.categoryExpenseTotals.getValue(1), 0.001)
        }

    @Test
    fun state_shouldExcludeOlderMonths_fromCategoryExpenseTotals() =
        runViewModelTest {
            val food = Category(id = 1, name = "Cibo", type = "EXPENSE")
            every { getCategoriesUseCase() } returns flowOf(Result.success(listOf(food)))
            val lastMonth = expenseTransaction("Cibo", -50.0).copy(timestamp = daysAgoMillis(45))
            every { getTransactionsUseCase() } returns flowOf(Result.success(listOf(lastMonth)))
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertEquals(null, viewModel.state.value.categoryExpenseTotals[1])
        }

    @Test
    fun state_shouldExcludeIncomeTransactions_fromCategoryExpenseTotals() =
        runViewModelTest {
            val salary = Category(id = 1, name = "Stipendio", type = "INCOME")
            every { getCategoriesUseCase() } returns flowOf(Result.success(listOf(salary)))
            val income = expenseTransaction("Stipendio", 1000.0).copy(type = TransactionType.INCOME)
            every { getTransactionsUseCase() } returns flowOf(Result.success(listOf(income)))
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertEquals(null, viewModel.state.value.categoryExpenseTotals[1])
        }

    private fun daysAgoMillis(days: Int): Long = System.currentTimeMillis() - days * 24 * 60 * 60 * 1000L

    // ── SORT ORDER & VISIBILITY ─────────────────────────────────────────────

    @Test
    fun state_shouldSortExpenseCategoriesBySortOrder_whenCategoriesAreOutOfOrder() =
        runViewModelTest {
            val categories =
                listOf(
                    Category(
                        id = 1,
                        name = "Second",
                        icon = "category",
                        color = 0xFFE57373,
                        type = "EXPENSE",
                        sortOrder = 1,
                    ),
                    Category(
                        id = 2,
                        name = "First",
                        icon = "category",
                        color = 0xFFE57373,
                        type = "EXPENSE",
                        sortOrder = 0,
                    ),
                )
            every { getCategoriesUseCase() } returns flowOf(Result.success(categories))
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertEquals(
                listOf("First", "Second"),
                viewModel.state.value.expenseCategories
                    .map { it.name },
            )
        }

    @Test
    fun state_shouldExcludeHiddenCategories_fromVisibleLists() =
        runViewModelTest {
            val categories =
                listOf(
                    Category(
                        id = 1,
                        name = "Visible",
                        icon = "category",
                        color = 0xFFE57373,
                        type = "EXPENSE",
                    ),
                    Category(
                        id = 2,
                        name = "Hidden",
                        icon = "category",
                        color = 0xFFE57373,
                        type = "EXPENSE",
                        isHidden = true,
                    ),
                )
            every { getCategoriesUseCase() } returns flowOf(Result.success(categories))
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertEquals(
                listOf("Visible"),
                viewModel.state.value.expenseCategories
                    .map { it.name },
            )
        }

    @Test
    fun state_shouldExcludeHiddenCategoriesFromVisibleLists() =
        runViewModelTest {
            val categories =
                listOf(
                    Category(
                        id = 1,
                        name = "Hidden Expense",
                        icon = "category",
                        color = 0xFFE57373,
                        type = "EXPENSE",
                        isHidden = true,
                    ),
                    Category(
                        id = 2,
                        name = "Hidden Income",
                        icon = "category",
                        color = 0xFF51CF66,
                        type = "INCOME",
                        isHidden = true,
                    ),
                )
            every { getCategoriesUseCase() } returns flowOf(Result.success(categories))
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertTrue(viewModel.state.value.expenseCategories.isEmpty())
            assertTrue(viewModel.state.value.incomeCategories.isEmpty())
        }

    @Test
    fun setCategoryUnhidden_shouldCallUpdateUseCaseWithIsHiddenFalse() =
        runViewModelTest {
            val viewModel = buildViewModel()
            val category =
                Category(
                    id = 1,
                    name = "Food",
                    icon = "category",
                    color = 0xFFE57373,
                    isHidden = true,
                )

            viewModel.emitEvent(CategoryEvent.SetCategoryHiddenEvent(category, false))
            advanceUntilIdle()

            coVerify(exactly = 1) { updateCategoryUseCase(category.copy(isHidden = false)) }
        }

    @Test
    fun addCategory_shouldAppendSortOrder_whenCategoriesOfSameTypeAlreadyExist() =
        runViewModelTest {
            val categories =
                listOf(
                    Category(
                        id = 1,
                        name = "Food",
                        icon = "category",
                        color = 0xFFE57373,
                        type = "EXPENSE",
                        sortOrder = 2,
                    ),
                )
            every { getCategoriesUseCase() } returns flowOf(Result.success(categories))
            val viewModel = buildViewModel()
            advanceUntilIdle()

            viewModel.emitEvent(CategoryEvent.AddCategoryEvent("New", "category", 0xFFE57373, "EXPENSE"))
            advanceUntilIdle()

            coVerify(exactly = 1) { insertCategoryUseCase(match { it.name == "New" && it.sortOrder == 3 }) }
        }

    @Test
    fun setCategoryHidden_shouldCallUpdateUseCaseWithInvertedIsHidden_andNotSyncTransactions() =
        runViewModelTest {
            val viewModel = buildViewModel()
            val category =
                Category(
                    id = 1,
                    name = "Food",
                    icon = "category",
                    color = 0xFFE57373,
                    isHidden = false,
                )

            viewModel.emitEvent(CategoryEvent.SetCategoryHiddenEvent(category, true))
            advanceUntilIdle()

            coVerify(exactly = 1) { updateCategoryUseCase(category.copy(isHidden = true)) }
            coVerify(exactly = 0) { syncTransactionCategoriesUseCase(any()) }
        }

    @Test
    fun reorderCategories_shouldPersistOnlyCategoriesWhoseSortOrderChanged() =
        runViewModelTest {
            val viewModel = buildViewModel()
            val unchanged =
                Category(id = 1, name = "First", icon = "category", color = 0xFFE57373, sortOrder = 0)
            val changed =
                Category(id = 2, name = "Second", icon = "category", color = 0xFFE57373, sortOrder = 5)

            viewModel.emitEvent(CategoryEvent.ReorderCategoriesEvent(listOf(unchanged, changed)))
            advanceUntilIdle()

            coVerify(exactly = 0) { updateCategoryUseCase(unchanged) }
            coVerify(exactly = 1) { updateCategoryUseCase(changed.copy(sortOrder = 1)) }
        }

    // ── ERROR HANDLING ──────────────────────────────────────────────────────

    @Test
    fun addCategory_shouldNotUpdateState_whenInsertUseCaseReturnsDuplicateNameFailure() =
        runViewModelTest {
            coEvery { insertCategoryUseCase(any()) } returns
                Result.failure(CategoryException.DuplicateName("Food"))
            val viewModel = buildViewModel()

            viewModel.emitEvent(CategoryEvent.AddCategoryEvent("Food", "category", 0xFFE57373, "EXPENSE"))
            advanceUntilIdle()

            coVerify(exactly = 1) { insertCategoryUseCase(any()) }
            assertTrue(
                viewModel.state.value.categories
                    .isEmpty(),
            )
        }

    @Test
    fun addCategory_shouldNotUpdateState_whenInsertUseCaseReturnsInvalidAmountFailure() =
        runViewModelTest {
            coEvery { insertCategoryUseCase(any()) } returns
                Result.failure(IllegalArgumentException("Invalid amount"))
            val viewModel = buildViewModel()

            viewModel.emitEvent(CategoryEvent.AddCategoryEvent("Food", "category", 0xFFE57373, "EXPENSE"))
            advanceUntilIdle()

            coVerify(exactly = 1) { insertCategoryUseCase(any()) }
            assertTrue(
                viewModel.state.value.categories
                    .isEmpty(),
            )
        }

    @Test
    fun updateCategory_shouldNotBeLoading_whenUpdateUseCaseReturnsNotFoundFailure() =
        runViewModelTest {
            coEvery { updateCategoryUseCase(any()) } returns
                Result.failure(CategoryException.NotFound("Nonexistent"))
            val viewModel = buildViewModel()
            val category =
                Category(id = 99, name = "Nonexistent", icon = "icon", color = 0xFF000000)

            viewModel.emitEvent(CategoryEvent.UpdateCategoryEvent(category))
            advanceUntilIdle()

            coVerify(exactly = 1) { updateCategoryUseCase(category) }
            assertEquals(false, viewModel.state.value.isLoading)
        }

    @Test
    fun deleteCategory_shouldNotBeLoading_whenDeleteUseCaseReturnsNotFoundFailure() =
        runViewModelTest {
            coEvery { deleteCategoryUseCase(any()) } returns
                Result.failure(CategoryException.NotFound("Nonexistent"))
            val viewModel = buildViewModel()
            val category =
                Category(id = 99, name = "Nonexistent", icon = "icon", color = 0xFF000000)

            viewModel.emitEvent(CategoryEvent.DeleteCategoryEvent(category))
            advanceUntilIdle()

            coVerify(exactly = 1) { deleteCategoryUseCase(category) }
            assertEquals(false, viewModel.state.value.isLoading)
        }

    @Test
    fun state_shouldHaveEmptyCategories_whenGetCategoriesUseCaseFails() =
        runViewModelTest {
            every { getCategoriesUseCase() } returns
                flowOf(Result.failure(RuntimeException("Failed to load categories")))
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertTrue(
                viewModel.state.value.categories
                    .isEmpty(),
            )
        }

    private fun buildViewModel(): CategoriesViewModel =
        CategoriesViewModel(
            getCategoriesUseCase = getCategoriesUseCase,
            insertCategoryUseCase = insertCategoryUseCase,
            updateCategoryUseCase = updateCategoryUseCase,
            deleteCategoryUseCase = deleteCategoryUseCase,
            syncTransactionCategoriesUseCase = syncTransactionCategoriesUseCase,
            restoreDefaultCategoriesUseCase = restoreDefaultCategoriesUseCase,
            getCategoryBudgetsUseCase = getCategoryBudgetsUseCase,
            setCategoryBudgetUseCase = setCategoryBudgetUseCase,
            deleteCategoryBudgetUseCase = deleteCategoryBudgetUseCase,
            getTransactionsUseCase = getTransactionsUseCase,
            findOrphanCategoriesUseCase = findOrphanCategoriesUseCase,
            analyticsManager = analyticsManager,
        )
}
