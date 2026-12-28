package com.antcashmanager.domain.usecase.category

import com.antcashmanager.domain.model.ALL_DEFAULT_CATEGORIES
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.DEFAULT_EXPENSE_CATEGORIES
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.testutil.BaseUseCaseTest
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlin.test.Test

class CategoryUseCasesTest : BaseUseCaseTest() {
    private val categoryRepository: CategoryRepository = mockk()

    @Test
    fun ensureDefaultCategories_shouldInsertExpenseAndIncomeDefaults_whenNoneExist() = runUnitTest {
        coEvery { categoryRepository.getStoredCategories() } returns emptyList()
        coEvery { categoryRepository.insertCategory(any()) } returns 1L

        EnsureDefaultCategoriesUseCase(categoryRepository, testDispatcher).invoke().getOrThrow()

        coVerify(atLeast = 1) { categoryRepository.insertCategory(match { it.type == "EXPENSE" && it.isDefault }) }
        coVerify(atLeast = 1) { categoryRepository.insertCategory(match { it.type == "INCOME" && it.isDefault }) }
    }

    @Test
    fun ensureDefaultCategories_shouldInsertOnlyMissingDefault_whenOthersExist() = runUnitTest {
        val others = ALL_DEFAULT_CATEGORIES.filterNot { it.name == "Cibo" }
        coEvery { categoryRepository.getStoredCategories() } returns others
        coEvery { categoryRepository.insertCategory(any()) } returns 1L

        EnsureDefaultCategoriesUseCase(categoryRepository, testDispatcher).invoke().getOrThrow()

        coVerify(exactly = 1) { categoryRepository.insertCategory(match { it.name == "Cibo" && it.isDefault }) }
    }

    @Test
    fun ensureDefaultCategories_shouldNotInsert_whenDefaultIsHidden() = runUnitTest {
        val stored = ALL_DEFAULT_CATEGORIES.map { if (it.name == "Cibo") it.copy(isHidden = true) else it }
        coEvery { categoryRepository.getStoredCategories() } returns stored

        EnsureDefaultCategoriesUseCase(categoryRepository, testDispatcher).invoke().getOrThrow()

        coVerify(exactly = 0) { categoryRepository.insertCategory(any()) }
    }

    @Test
    fun ensureDefaultCategories_shouldNotDuplicate_whenDefaultWasRenamed() = runUnitTest {
        val cibo = DEFAULT_EXPENSE_CATEGORIES.first { it.name == "Cibo" }
        val stored = ALL_DEFAULT_CATEGORIES.filterNot { it.name == "Cibo" } + cibo.copy(name = "Food")
        coEvery { categoryRepository.getStoredCategories() } returns stored

        EnsureDefaultCategoriesUseCase(categoryRepository, testDispatcher).invoke().getOrThrow()

        coVerify(exactly = 0) { categoryRepository.insertCategory(any()) }
    }

    @Test
    fun restoreDefaultCategories_shouldInsertDefaults_whenNoDefaultsExist() = runUnitTest {
        coEvery { categoryRepository.getStoredCategories() } returns emptyList()
        coEvery { categoryRepository.insertCategory(any()) } returns 1L

        RestoreDefaultCategoriesUseCase(categoryRepository, testDispatcher).invoke().getOrThrow()

        coVerify(atLeast = 1) { categoryRepository.insertCategory(match { it.isDefault }) }
    }

    @Test
    fun deleteAllCategories_shouldDelegateToRepository_whenCalled() = runUnitTest {
        coEvery { categoryRepository.deleteAllCategories() } just Runs

        DeleteAllCategoriesUseCase(categoryRepository, testDispatcher).invoke().getOrThrow()

        coVerify(exactly = 1) { categoryRepository.deleteAllCategories() }
    }
}
