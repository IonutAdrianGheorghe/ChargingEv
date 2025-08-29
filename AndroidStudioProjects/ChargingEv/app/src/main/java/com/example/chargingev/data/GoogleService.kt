// data/GoogleService.kt
package com.example.chargingev.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object GoogleService {
    private val client = OkHttpClient.Builder().build()

    val directions: DirectionsApi = Retrofit.Builder()
        .baseUrl("https://maps.googleapis.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(DirectionsApi::class.java)
}
