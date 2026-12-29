package com.antcashmanager.data.repository

import com.antcashmanager.data.local.dao.CategoryBudgetDao
import com.antcashmanager.data.local.entity.toEntity
import com.antcashmanager.domain.model.CategoryBudget
import com.antcashmanager.domain.repository.CategoryBudgetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

public class CategoryBudgetRepositoryImpl(
    private val dao: CategoryBudgetDao,
) : CategoryBudgetRepository {

    override fun getBudgets(): Flow<List<CategoryBudget>> =
        dao.getAll()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.Default)

    override suspend fun setBudget(budget: CategoryBudget) {
        dao.upsert(budget.toEntity())
    }

    override suspend fun deleteBudget(categoryId: Long) {
        dao.deleteById(categoryId)
    }

    override suspend fun deleteAllBudgets() {
        dao.deleteAll()
    }
}
