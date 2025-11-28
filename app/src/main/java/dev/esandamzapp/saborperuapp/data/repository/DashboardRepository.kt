package dev.esandamzapp.saborperuapp.data.repository


import dev.esandamzapp.saborperuapp.data.model.AverageNutrients
import dev.esandamzapp.saborperuapp.data.model.GlobalStats
import dev.esandamzapp.saborperuapp.data.model.MealCount
import dev.esandamzapp.saborperuapp.data.model.NutrientRatio
import dev.esandamzapp.saborperuapp.data.model.TopMeal
import dev.esandamzapp.saborperuapp.data.remote.ApiService

class DashboardRepository(private val api: ApiService) {

    // 🔹 Promedios de nutrientes
    suspend fun getAverageNutrients(usuarioId: Int): AverageNutrients {
        return api.getAverageNutrients(usuarioId)
    }

    // 🔹 Conteo de comidas (últimos 7 días)
    suspend fun getMealCount(usuarioId: Int): List<MealCount> {
        return api.getMealCount(usuarioId)
    }

    // 🔹 Platos más consumidos
    suspend fun getTopMeals(usuarioId: Int): List<TopMeal> {
        return api.getTopMeals(usuarioId)
    }

    // 🔹 Estadísticas globales (todos los usuarios)
    suspend fun getGlobalStats(): GlobalStats {
        return api.getGlobalStats()
    }

    suspend fun getNutrientRatio(userId: Int): NutrientRatio {
        return api.getNutrientRatio(userId)
    }

    suspend fun getWeeklyCalories(usuarioId: Int) = api.getWeeklyCalories(usuarioId)


}
