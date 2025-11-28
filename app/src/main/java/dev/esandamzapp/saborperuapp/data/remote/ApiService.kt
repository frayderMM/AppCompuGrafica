package dev.esandamzapp.saborperuapp.data.remote

import dev.esandamzapp.saborperuapp.data.model.AverageNutrients
import dev.esandamzapp.saborperuapp.data.model.BarcodeReadResponse
import dev.esandamzapp.saborperuapp.data.model.LoginRequest
import dev.esandamzapp.saborperuapp.data.model.LoginResponse
import dev.esandamzapp.saborperuapp.data.model.RegisterRequest
import dev.esandamzapp.saborperuapp.data.model.GenericResponse
import dev.esandamzapp.saborperuapp.data.model.GlobalStats
import dev.esandamzapp.saborperuapp.data.model.HistoryItem
import dev.esandamzapp.saborperuapp.data.model.MealCount
import dev.esandamzapp.saborperuapp.data.model.MealHistoryCreate
import dev.esandamzapp.saborperuapp.data.model.MealHistoryResponse
import dev.esandamzapp.saborperuapp.data.model.NutrientRatio
import dev.esandamzapp.saborperuapp.data.model.PredictionResult
import dev.esandamzapp.saborperuapp.data.model.ProductLookupResponse
import dev.esandamzapp.saborperuapp.data.model.RegisterResponse
import dev.esandamzapp.saborperuapp.data.model.S3LoadResponse
import dev.esandamzapp.saborperuapp.data.model.TopMeal
import dev.esandamzapp.saborperuapp.data.model.Usuario
import dev.esandamzapp.saborperuapp.data.model.UsuarioRequest
import dev.esandamzapp.saborperuapp.data.model.WeeklyCalories
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // 🔹 LOGIN
    @POST("/auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    // 🔹 REGISTRO
    @POST("/auth/register")
    fun register(@Body request: RegisterRequest): Call<RegisterResponse>

    // 🔹 PREDICCIÓN (ya lo tienes)
    @Multipart
    @POST("/predict")
    fun uploadImage(@Part image: MultipartBody.Part): Call<PredictionResult>


    @GET("usuario/{user_id}")
    suspend fun getUsuario(@Path("user_id") userId: Int): Usuario

    @PUT("usuario/{user_id}")
    suspend fun updateUsuario(@Path("user_id") userId: Int, @Body usuario: Usuario): Usuario


    @POST("/usuario/")
    fun crearUsuario(@Body usuario: UsuarioRequest): Call<Usuario>



    @Multipart
    @POST("/upload/profile-image")
    suspend fun uploadProfileImage(
        @Part file: MultipartBody.Part
    ): S3LoadResponse


    @Multipart
    @POST("barcode/read")
    suspend fun readBarcode(
        @Part file: MultipartBody.Part
    ): BarcodeReadResponse

    @GET("barcode/lookup/{code}")
    suspend fun lookupProduct(
        @Path("code") code: String
    ): ProductLookupResponse

    // 🔹 HISTORIAL DE COMIDAS
    @GET("meal-history/{usuario_id}")
    suspend fun getMealHistory(
        @Path("usuario_id") usuarioId: Int
    ): List<HistoryItem>

    @Multipart
    @POST("/upload/meal-image")
    suspend fun uploadMealImage(
        @Part file: MultipartBody.Part
    ): S3LoadResponse

    @POST("/meal-history/")
    suspend fun saveMealHistory(
        @Body record: MealHistoryCreate
    ): MealHistoryResponse

    // 🔹 OBTENER ÚLTIMO PLATO REGISTRADO
    @GET("meal-history/latest-by-user/{user_id}")
    suspend fun getLatestMeal(
        @Path("user_id") userId: Int
    ): HistoryItem


    @GET("dashboard/average-nutrients/{usuario_id}")
    suspend fun getAverageNutrients(@Path("usuario_id") usuarioId: Int): AverageNutrients

    @GET("dashboard/meal-count/{usuario_id}")
    suspend fun getMealCount(@Path("usuario_id") usuarioId: Int): List<MealCount>

    @GET("dashboard/top-meals/{usuario_id}")
    suspend fun getTopMeals(@Path("usuario_id") usuarioId: Int): List<TopMeal>

    @GET("dashboard/global-stats")
    suspend fun getGlobalStats(): GlobalStats

    @GET("dashboard/nutrient-ratio/{user_id}")
    suspend fun getNutrientRatio(@Path("user_id") userId: Int): NutrientRatio

    @GET("dashboard/weekly-calories/{usuario_id}")
    suspend fun getWeeklyCalories(@Path("usuario_id") usuarioId: Int): List<WeeklyCalories>









}
