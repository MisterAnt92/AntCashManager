package com.antcashmanager.domain.usecase.category

import com.antcashmanager.domain.model.CategoryBudget
import com.antcashmanager.domain.repository.CategoryBudgetRepository
import com.antcashmanager.testutil.BaseUseCaseTest
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals

class CategoryBudgetUseCasesTest : BaseUseCaseTest() {
    private val repository: CategoryBudgetRepository = mockk()
    private val budget = CategoryBudget(categoryId = 3L, monthlyLimit = 250.0)

    @Test
    fun getCategoryBudgets_shouldEmitRepositoryBudgets_whenCalled() = runUnitTest {
        every { repository.getBudgets() } returns flowOf(listOf(budget))

        val result = GetCategoryBudgetsUseCase(repository, testDispatcher).invoke().first().getOrThrow()

        assertEquals(listOf(budget), result)
    }

    @Test
    fun setCategoryBudget_shouldPersistBudget_whenCalled() = runUnitTest {
        coEvery { repository.setBudget(budget) } just Runs

        SetCategoryBudgetUseCase(repository, testDispatcher).invoke(budget).getOrThrow()

        coVerify(exactly = 1) { repository.setBudget(budget) }
    }

    @Test
    fun deleteCategoryBudget_shouldDeleteByCategoryId_whenCalled() = runUnitTest {
        coEvery { repository.deleteBudget(3L) } just Runs

        DeleteCategoryBudgetUseCase(repository, testDispatcher).invoke(3L).getOrThrow()

        coVerify(exactly = 1) { repository.deleteBudget(3L) }
    }
}
