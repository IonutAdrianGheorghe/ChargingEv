package com.example.chargingev.util

import com.example.chargingev.data.OcmPoiDto
import com.google.android.gms.maps.model.LatLng

// O singură dată definim RouteStation aici în util
data class RouteStation(
    val poi: OcmPoiDto,
    val routeKm: Double
)

/**
 * Returnează următoarea stație DIN FAȚA ta pe traseu
 */
fun nextStationAhead(
    route: List<LatLng>,
    cumKm: DoubleArray,
    stations: List<OcmPoiDto>,
    currentKm: Double
): RouteStation? {
    return stations.map {
        val p = LatLng(it.address.lat, it.address.lon)
        val km = routeKmForPoint(p, route, cumKm)
        RouteStation(it, km)
    }
        .filter { it.routeKm > currentKm + 0.2 } // doar stațiile aflate în față (>200m)
        .minByOrNull { it.routeKm } // ia cea mai apropiată
}
