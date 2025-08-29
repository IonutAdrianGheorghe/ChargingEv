package com.example.chargingev.data

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface OcmApi {
    @GET("v3/poi/")
    suspend fun getPoi(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("distance") radiusKm: Double = 10.0,
        @Query("distanceunit") unit: String = "KM",
        @Query("maxresults") max: Int = 100,
        @Query("compact") compact: Boolean = true,
        @Query("verbose") verbose: Boolean = false,
        @Query("key") apiKey: String,
        @Header("Accept") accept: String = "application/json"
    ): List<OcmPoiDto>
}