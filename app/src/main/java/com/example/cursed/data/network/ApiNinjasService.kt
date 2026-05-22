package com.example.cursed.data.network

import com.example.cursed.data.model.CityCoordinatesResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiNinjasService {
    @GET("v1/city")
    suspend fun getCityCoordinates(
        @Header("X-Api-Key") apiKey: String,
        @Query("name") cityName: String
    ): List<CityCoordinatesResponse>
}
