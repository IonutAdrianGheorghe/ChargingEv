// util/RouteUtils.kt
package com.example.chargingev.util

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.google.maps.android.SphericalUtil

fun decodePolyline(points: String): List<LatLng> = PolyUtil.decode(points)

/** Eșantionează traseul din ~N km în N km */
fun samplePolyline(route: List<LatLng>, everyKm: Double = 10.0): List<LatLng> {
    if (route.size < 2) return route
    val out = mutableListOf(route.first())
    var acc = 0.0
    for (i in 1 until route.size) {
        val dKm = SphericalUtil.computeDistanceBetween(route[i-1], route[i]) / 1000.0
        acc += dKm
        if (acc >= everyKm) {
            out += route[i]
            acc = 0.0
        }
    }
    if (out.last() != route.last()) out += route.last()
    return out
}

/** lungimea cumulată pe fiecare punct al rutei (km) */
fun cumulativeKm(route: List<LatLng>): DoubleArray {
    val c = DoubleArray(route.size)
    for (i in 1 until route.size) {
        c[i] = c[i-1] + SphericalUtil.computeDistanceBetween(route[i-1], route[i]) / 1000.0
    }
    return c
}

/** distanța pe rută (km) până la proiecția punctului p (aprox. cel mai apropiat segment) */
fun routeKmForPoint(p: LatLng, route: List<LatLng>, cumKm: DoubleArray): Double {
    var bestKm = 0.0
    var bestDist = Double.MAX_VALUE
    for (i in 1 until route.size) {
        // distanță de la punct la segmentul [i-1, i]
        val dist = com.google.maps.android.PolyUtil.distanceToLine(p, route[i-1], route[i])
        if (dist < bestDist) {
            // cât din segment am parcurs până la proiecție (aproximăm cu raportul distanței până la capete)
            val seg = route[i-1] to route[i]
            val segLen = SphericalUtil.computeDistanceBetween(seg.first, seg.second)
            // proiecția nu e returnată direct; estimăm folosind cel mai apropiat capăt
            val a = SphericalUtil.computeDistanceBetween(p, seg.first)
            val b = SphericalUtil.computeDistanceBetween(p, seg.second)
            val along = segLen - b // aproximare; pentru precizie mare scriem o "project" reală
            val alongKm = along.coerceIn(0.0, segLen) / 1000.0
            bestKm = cumKm[i-1] + alongKm
            bestDist = dist
        }
    }
    return bestKm
}
