package com.example.chargingev.data

import com.example.chargingev.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object OcmService {
    private const val BASE_URL = "https://api.openchargemap.io/"

    private val logger = HttpLoggingInterceptor().apply {
        // pentru debug poți folosi BODY; revino la BASIC/HEADERS după
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("Accept", "application/json")
                .header("User-Agent", "ChargingEv/1.0 (contact: you@example.com)")
                .header("X-API-Key", BuildConfig.OCM_API_KEY)   // header cu cheia OCM
                .build()
            chain.proceed(req)
        }
        .addInterceptor(logger)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())      // ← important pentru Kotlin nullability
        .build()

    val api: OcmApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OcmApi::class.java)
}
