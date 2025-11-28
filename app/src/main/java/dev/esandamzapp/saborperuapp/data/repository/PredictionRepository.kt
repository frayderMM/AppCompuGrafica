package dev.esandamzapp.saborperuapp.data.repository

import dev.esandamzapp.saborperuapp.data.model.MealHistoryCreate
import dev.esandamzapp.saborperuapp.data.model.MealHistoryResponse
import dev.esandamzapp.saborperuapp.data.model.PredictionResult
import dev.esandamzapp.saborperuapp.data.remote.ApiClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import retrofit2.Call

class PredictionRepository {

    fun predictImage(imageFile: File): Call<PredictionResult> {
        val requestBody = RequestBody.create("image/*".toMediaTypeOrNull(), imageFile)
        val multipart = MultipartBody.Part.createFormData("file", imageFile.name, requestBody)
        return ApiClient.instance.uploadImage(multipart)
    }


    suspend fun uploadMealImageToS3(file: File): String? {
        val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
        val multipart = MultipartBody.Part.createFormData("file", file.name, requestBody)

        val response = ApiClient.instance.uploadMealImage(multipart)
        return response.url // Devuelve la URL pública o null
    }

    suspend fun saveMealHistory(record: MealHistoryCreate): MealHistoryResponse {
        return ApiClient.instance.saveMealHistory(record)
    }


}
