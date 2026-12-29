package com.antcashmanager.domain.usecase.category

import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.testutil.testCategory
import com.antcashmanager.testutil.testTransaction
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FindOrphanCategoriesUseCaseTest {
    private val useCase = FindOrphanCategoriesUseCase()

    @Test
    fun returnsEmptyList_whenAllTransactionCategoriesExist() =
        runTest {
            val categories = listOf(testCategory { name = "Food"; type = "EXPENSE" })
            val transactions = listOf(testTransaction { category = "Food"; type = TransactionType.EXPENSE })

            val result = useCase(FindOrphanCategoriesUseCase.Params(transactions, categories)).getOrThrow()

            assertTrue(result.isEmpty())
        }

    @Test
    fun returnsOrphan_whenTransactionCategoryNoLongerExists() =
        runTest {
            val categories = listOf(testCategory { name = "Divertimento"; type = "EXPENSE" })
            val transactions =
                listOf(
                    testTransaction { category = "Divertimento & Spettacolo"; type = TransactionType.EXPENSE },
                    testTransaction { category = "Divertimento & Spettacolo"; type = TransactionType.EXPENSE },
                    testTransaction { category = "Divertimento"; type = TransactionType.EXPENSE },
                )

            val result = useCase(FindOrphanCategoriesUseCase.Params(transactions, categories)).getOrThrow()

            assertEquals(1, result.size)
            assertEquals("Divertimento & Spettacolo", result[0].name)
            assertEquals("EXPENSE", result[0].type)
            assertEquals(2, result[0].transactionCount)
        }

    @Test
    fun treatsSameNameAsOrphan_whenTypeDiffersFromExistingCategory() =
        runTest {
            // Una categoria "Regali" esiste solo come EXPENSE: una transazione INCOME con lo
            // stesso nome non deve essere considerata coperta (match per nome+tipo).
            val categories = listOf(testCategory { name = "Regali"; type = "EXPENSE" })
            val transactions = listOf(testTransaction { category = "Regali"; type = TransactionType.INCOME })

            val result = useCase(FindOrphanCategoriesUseCase.Params(transactions, categories)).getOrThrow()

            assertEquals(1, result.size)
            assertEquals("INCOME", result[0].type)
        }

    @Test
    fun returnsEmptyList_whenNoTransactions() =
        runTest {
            val result =
                useCase(FindOrphanCategoriesUseCase.Params(emptyList(), listOf(testCategory()))).getOrThrow()

            assertTrue(result.isEmpty())
        }
}
