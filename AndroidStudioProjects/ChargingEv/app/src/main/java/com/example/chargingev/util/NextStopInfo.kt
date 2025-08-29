package com.example.chargingev.util

import com.example.chargingev.data.OcmPoiDto
import com.example.chargingev.domain.*
import com.google.android.gms.maps.model.LatLng
import kotlin.math.max

data class NextStopInfo(
    val poi: OcmPoiDto,
    val kmToStop: Double,
    val etaMinutes: Int,
    val socAtArrival: Double
)

fun findNextStopLive(
    currentKm: Double,
    speedKmh: Double,
    socPercent: Double,
    vehicle: VehicleProfile,
    route: List<LatLng>,
    cumKm: DoubleArray,
    stations: List<OcmPoiDto>,
    minGapKm: Double = 0.2
): NextStopInfo? {
    // Autonomie totală pe baza SOC curent + viteză
    val range = rangeKm(vehicle, EnergyState(socPercent), speedKmh)
    val maxReachKm = currentKm + range

    val ahead = stations.map {
        val km = routeKmForPoint(
            LatLng(it.address.lat, it.address.lon),
            route,
            cumKm
        )
        it to km
    }
        // doar stațiile din față și accesibile
        .filter { (_, km) -> km > currentKm + minGapKm && km <= maxReachKm }
        .minByOrNull { it.second }

    return ahead?.let { (poi, km) ->
        val dist = km - currentKm
        val eta = if (speedKmh > 1.0) (dist / speedKmh * 60).toInt() else 999
        val socAtArr = max(0.0, socPercent - dist / range * socPercent)
        NextStopInfo(poi, dist, eta, socAtArr)
    }
}
