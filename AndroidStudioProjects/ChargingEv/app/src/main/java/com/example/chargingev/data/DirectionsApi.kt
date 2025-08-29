// data/DirectionsApi.kt
package com.example.chargingev.data

import retrofit2.http.GET
import retrofit2.http.Query

data class DirectionsResponse(
    val routes: List<Route>
) {
    data class Route(val overview_polyline: Poly)
    data class Poly(val points: String)
}

interface DirectionsApi {
    @GET("maps/api/directions/json")
    suspend fun getRoute(
        @Query("origin")  origin: String,      // "lat,lng"
        @Query("destination") destination: String,
        @Query("key") key: String
    ): DirectionsResponse
}
