package com.antcashmanager.domain.usecase.category

import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.testutil.BaseUseCaseTest
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test

class CategoryUseCasesTest : BaseUseCaseTest() {
    private val categoryRepository: CategoryRepository = mockk()

    @Test
    fun ensureDefaultCategories_shouldInsertExpenseAndIncomeDefaults_whenNoneExist() = runUnitTest {
        every { categoryRepository.getAllCategories() } returns flowOf(emptyList())
        coEvery { categoryRepository.insertCategory(any()) } returns 1L

        EnsureDefaultCategoriesUseCase(categoryRepository, testDispatcher).invoke().getOrThrow()

        coVerify(atLeast = 1) { categoryRepository.insertCategory(match { it.type == "EXPENSE" && it.isDefault }) }
        coVerify(atLeast = 1) { categoryRepository.insertCategory(match { it.type == "INCOME" && it.isDefault }) }
    }

    @Test
    fun ensureDefaultCategories_shouldInsertOnlyIncomeDefaults_whenExpenseDefaultsExist() = runUnitTest {
        val expenseDefault = Category(id = 1L, name = "Food", type = "EXPENSE", isDefault = true)
        every { categoryRepository.getAllCategories() } returns flowOf(listOf(expenseDefault))
        coEvery { categoryRepository.insertCategory(any()) } returns 1L

        EnsureDefaultCategoriesUseCase(categoryRepository, testDispatcher).invoke().getOrThrow()

        coVerify(exactly = 0) { categoryRepository.insertCategory(match { it.type == "EXPENSE" }) }
        coVerify(atLeast = 1) { categoryRepository.insertCategory(match { it.type == "INCOME" }) }
    }

    @Test
    fun restoreDefaultCategories_shouldInsertDefaults_whenNoDefaultsExist() = runUnitTest {
        every { categoryRepository.getAllCategories() } returns flowOf(emptyList())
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
