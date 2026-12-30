package com.example.data.repository

import com.example.data.local.CalculationHistoryDao
import com.example.data.local.CalculationHistoryEntity
import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: CalculationHistoryDao) {
    val allHistory: Flow<List<CalculationHistoryEntity>> = dao.getAllHistory()
    val favorites: Flow<List<CalculationHistoryEntity>> = dao.getFavorites()

    fun getRecent(limit: Int = 8): Flow<List<CalculationHistoryEntity>> = dao.getRecentHistory(limit)

    fun getByCategory(category: String): Flow<List<CalculationHistoryEntity>> =
        dao.getHistoryByCategory(category)

    suspend fun save(
        category: String,
        title: String,
        expression: String,
        result: String,
        details: String = ""
    ): Long {
        return dao.insert(
            CalculationHistoryEntity(
                category = category,
                title = title,
                expression = expression,
                result = result,
                details = details,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun setFavorite(id: Long, isFavorite: Boolean) = dao.updateFavorite(id, isFavorite)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}
