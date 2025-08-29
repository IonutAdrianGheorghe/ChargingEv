package com.example.chargingev.domain

data class VehicleProfile(
    val capacityKWh: Double,
    val consumptionKWhPer100km: Double // la ~90 km/h (valoarea „de bază”)
)

// Curbă simplă (interpolare) – poți regla după mașină
private val speedCurve = listOf(
    0.0 to 0.0,
    50.0 to 14.0,
    80.0 to 16.0,
    100.0 to 18.0,
    120.0 to 22.0,
    130.0 to 25.0
)

fun consumptionAtSpeed(speedKmh: Double, base: Double): Double {
    val pts = speedCurve.sortedBy { it.first }
    val s = speedKmh.coerceIn(pts.first().first, pts.last().first)
    val i = pts.indexOfLast { it.first <= s }.coerceAtLeast(0)
    if (i == pts.lastIndex) return pts.last().second
    val (x1, y1) = pts[i]
    val (x2, y2) = pts[i + 1]
    val t = (s - x1) / (x2 - x1)
    val y = y1 + t * (y2 - y1)
    // ancorează de „base” (opțional): mix 50/50
    return 0.5 * y + 0.5 * base
}

data class EnergyState(
    val socPercent: Double // 0..100
)
fun rangeKm(vehicle: VehicleProfile, energy: EnergyState, speedKmh: Double?): Double {
    val cons = consumptionAtSpeed(speedKmh ?: 90.0, vehicle.consumptionKWhPer100km)
    val avail = vehicle.capacityKWh * (energy.socPercent / 100.0)
    return (avail / cons) * 100.0
}