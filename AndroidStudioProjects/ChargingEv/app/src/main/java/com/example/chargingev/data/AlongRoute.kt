package com.example.chargingev.data

import com.example.chargingev.BuildConfig
import com.example.chargingev.data.OcmService.api
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

suspend fun fetchChargersAlongRoute(
    samples: List<LatLng>,
    radiusKm: Double = 10.0
): List<OcmPoiDto> = coroutineScope {
    samples.map { p ->
        async {
            api.getPoi(
                lat = p.latitude,
                lon = p.longitude,
                radiusKm = radiusKm,
                apiKey = BuildConfig.OCM_API_KEY
            )
        }
    }.awaitAll()
        .flatten()
        .distinctBy { it.id }
}
