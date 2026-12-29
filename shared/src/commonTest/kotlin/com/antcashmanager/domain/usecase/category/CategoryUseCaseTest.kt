package com.antcashmanager.domain.usecase.category

import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.repository.CategoryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.BeforeTest
import kotlin.test.Test

class CategoryUseCaseTest {
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var categoriesFlow: MutableStateFlow<List<Category>>
    private lateinit var getCategoriesUseCase: GetCategoriesUseCase
    private lateinit var insertCategoryUseCase: InsertCategoryUseCase
    private lateinit var deleteCategoryUseCase: DeleteCategoryUseCase
    private lateinit var updateCategoryUseCase: UpdateCategoryUseCase

    @BeforeTest
    fun setup() {
        categoriesFlow = MutableStateFlow(emptyList())
        categoryRepository = mockk()
        every { categoryRepository.getAllCategories() } returns categoriesFlow
        getCategoriesUseCase = GetCategoriesUseCase(categoryRepository)
        insertCategoryUseCase = InsertCategoryUseCase(categoryRepository)
        deleteCategoryUseCase = DeleteCategoryUseCase(categoryRepository)
        updateCategoryUseCase = UpdateCategoryUseCase(categoryRepository)
    }

    @Test
    fun getCategoriesUseCaseReturnsAllCategories() =
        runTest {
            val category = Category(id = 1, name = "Food", icon = "category", color = 0xFFE57373)
            categoriesFlow.value = listOf(category)

            val result = getCategoriesUseCase().first().getOrThrow()

            assertEquals(1, result.size)
            assertEquals("Food", result.first().name)
        }

    @Test
    fun insertCategoryUseCaseAddsCategory() =
        runTest {
            val category = Category(name = "Transport", icon = "bus", color = 0xFF4FC3F7)
            coEvery { categoryRepository.insertCategory(category) } returns 1L

            val id = insertCategoryUseCase(category).getOrThrow()

            assertEquals(1L, id)
            coVerify(exactly = 1) { categoryRepository.insertCategory(category) }
        }

    @Test
    fun deleteCategoryUseCaseRemovesCategory() =
        runTest {
            val category = Category(id = 1, name = "Food", icon = "category", color = 0xFFE57373)
            coEvery { categoryRepository.deleteCategory(category) } returns Unit

            deleteCategoryUseCase(category).getOrThrow()

            coVerify(exactly = 1) { categoryRepository.deleteCategory(category) }
        }

    @Test
    fun updateCategoryUseCaseUpdatesCategory() =
        runTest {
            val category = Category(id = 1, name = "Food", icon = "category", color = 0xFFE57373)
            val updated = category.copy(name = "Groceries")
            coEvery { categoryRepository.updateCategory(updated) } returns Unit

            updateCategoryUseCase(updated).getOrThrow()

            coVerify(exactly = 1) { categoryRepository.updateCategory(updated) }
        }

    @Test
    fun getCategoriesUseCaseReturnsEmptyList_whenNoCategoriesStored() =
        runTest {
            val result = getCategoriesUseCase().first().getOrThrow()

            assertTrue(result.isEmpty())
        }
}
