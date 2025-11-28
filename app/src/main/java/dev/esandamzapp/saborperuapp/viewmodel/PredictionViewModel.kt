package dev.esandamzapp.saborperuapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.esandamzapp.saborperuapp.data.model.MealHistoryCreate
import dev.esandamzapp.saborperuapp.data.model.PredictionResult
import dev.esandamzapp.saborperuapp.data.model.Usuario
import dev.esandamzapp.saborperuapp.data.remote.ApiClient
import dev.esandamzapp.saborperuapp.data.repository.PredictionRepository
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class PredictionViewModel : ViewModel() {

    private val repository = PredictionRepository()

    // 🔹 Estados públicos observables
    val predictionResult = MutableLiveData<PredictionResult?>()
    val loading = MutableLiveData<Boolean>()
    val message = MutableLiveData<String>()
    val error = MutableLiveData<String>()

    // ============================================================
    // 🔹 1️⃣ Predicción del plato
    // ============================================================
    fun sendImageToApi(imageFile: File) {
        loading.value = true
        repository.predictImage(imageFile).enqueue(object : Callback<PredictionResult> {
            override fun onResponse(call: Call<PredictionResult>, response: Response<PredictionResult>) {
                loading.value = false
                if (response.isSuccessful) {
                    predictionResult.value = response.body()
                } else {
                    error.value = "Error: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<PredictionResult>, t: Throwable) {
                loading.value = false
                error.value = "Error de conexión: ${t.message}"
            }
        })
    }

    // ============================================================
    // 🔹 2️⃣ Subir imagen a S3 y guardar historial en BD
    // ============================================================
    fun uploadAndSaveMeal(file: File, usuarioId: Int, mealName: String, method: String) {
        viewModelScope.launch {
            try {
                loading.value = true

                // 1️⃣ Subir imagen a S3
                val imageUrl = repository.uploadMealImageToS3(file)
                    ?: throw Exception("No se recibió URL del S3")

                // 2️⃣ Crear el modelo para BD
                val record = MealHistoryCreate(
                    usuario_id = usuarioId,
                    meal_name = mealName,
                    method = method,
                    confidence = (predictionResult.value?.confianza ?: 0.0).toDouble(),
                    calories = (predictionResult.value?.informacion_nutricional?.calorias ?: 0.0).toDouble(),
                    proteins = (predictionResult.value?.informacion_nutricional?.proteina ?: 0.0).toDouble(),
                    fats = (predictionResult.value?.informacion_nutricional?.grasas ?: 0.0).toDouble(),
                    carbs = (predictionResult.value?.informacion_nutricional?.carbohidratos ?: 0.0).toDouble(),
                    image_url = imageUrl
                )

                // 3️⃣ Guardar en BD
                repository.saveMealHistory(record)

                message.value = "Comida guardada correctamente 🍽️"

            } catch (e: Exception) {
                error.value = e.message ?: "Error al guardar la comida"
            } finally {
                loading.value = false
            }
        }
    }

    // ============================================================
    // 🔹 3️⃣ Obtener ID interno del usuario
    // ============================================================
    private val _usuarioInfo = MutableLiveData<Usuario?>()
    val usuarioInfo: LiveData<Usuario?> = _usuarioInfo

    fun getUsuarioInfo(userId: Int) {
        viewModelScope.launch {
            try {
                val api = ApiClient.instance
                val result = api.getUsuario(userId)
                _usuarioInfo.postValue(result)
            } catch (e: Exception) {
                _usuarioInfo.postValue(null)
            }
        }
    }
}
