package dev.esandamzapp.saborperuapp.data.repository

import dev.esandamzapp.saborperuapp.data.model.HistoryItem
import dev.esandamzapp.saborperuapp.data.model.MealHistoryResponse
import dev.esandamzapp.saborperuapp.data.remote.ApiService

class HistoryRepository(private val api: ApiService) {
    suspend fun getHistory(usuarioId: Int): List<HistoryItem> {
        return api.getMealHistory(usuarioId)
    }

    suspend fun getLatestMeal(usuarioId: Int): HistoryItem {
        return api.getLatestMeal(usuarioId)
    }

}
