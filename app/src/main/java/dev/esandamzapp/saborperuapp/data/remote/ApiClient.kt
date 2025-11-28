package dev.esandamzapp.saborperuapp.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    //private const val BASE_URL = "http://54.167.68.134:8000/"//: 10.0.2.2 = localhost desde el emulador
    private const val BASE_URL = "https://api.saboresan.lat"

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
