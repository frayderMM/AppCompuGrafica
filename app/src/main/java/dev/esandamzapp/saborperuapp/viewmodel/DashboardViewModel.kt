package dev.esandamzapp.saborperuapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.esandamzapp.saborperuapp.data.model.AverageNutrients
import dev.esandamzapp.saborperuapp.data.model.GlobalStats
import dev.esandamzapp.saborperuapp.data.model.MealCount
import dev.esandamzapp.saborperuapp.data.model.TopMeal
import dev.esandamzapp.saborperuapp.data.model.NutrientRatio
import dev.esandamzapp.saborperuapp.data.model.WeeklyCalories
import dev.esandamzapp.saborperuapp.data.remote.ApiClient
import dev.esandamzapp.saborperuapp.data.repository.DashboardRepository
import kotlinx.coroutines.launch

/**
 * ViewModel para el Panel de Control (Dashboard)
 * Gestiona las llamadas al repositorio para obtener estadísticas del usuario.
 */
class DashboardViewModel : ViewModel() {

    // 🔹 Repositorio
    private val repo = DashboardRepository(ApiClient.instance)

    // 🔹 LiveData observables para UI
    val average = MutableLiveData<AverageNutrients>()          // Promedio de nutrientes
    val mealCount = MutableLiveData<List<MealCount>>()          // Conteo semanal de comidas
    val topMeals = MutableLiveData<List<TopMeal>>()             // Platos más frecuentes
    val globalStats = MutableLiveData<GlobalStats>()            // Estadísticas globales
    val nutrientRatio = MutableLiveData<NutrientRatio>()        // % proteínas, grasas, carbohidratos

    val isLoading = MutableLiveData<Boolean>()
    val errorMessage = MutableLiveData<String?>()
    val weeklyCalories = MutableLiveData<List<WeeklyCalories>>()

    /**
     * Carga todos los datos del Dashboard para el usuario especificado.
     */
    fun loadDashboard(usuarioId: Int) {
        viewModelScope.launch {
            try {
                isLoading.value = true
                errorMessage.value = null

                // Llamadas al repositorio
                average.value = repo.getAverageNutrients(usuarioId)
                mealCount.value = repo.getMealCount(usuarioId)
                topMeals.value = repo.getTopMeals(usuarioId)
                globalStats.value = repo.getGlobalStats()
                nutrientRatio.value = repo.getNutrientRatio(usuarioId)
                weeklyCalories.value = repo.getWeeklyCalories(usuarioId)

            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage.value = "Error al cargar datos: ${e.message}"
            } finally {
                isLoading.value = false
            }
        }
    }
}
