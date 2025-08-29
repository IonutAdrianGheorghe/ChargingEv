package com.example.chargingev.util

import com.example.chargingev.domain.EnergyState
import com.example.chargingev.domain.VehicleProfile
import java.math.BigDecimal

fun rangeKm(vehicle: VehicleProfile, energy: EnergyState, speedKmh: Double): Double {
    val capKWh = when (val v = try {
        vehicle.javaClass.getDeclaredField("capacityKWh").also { it.isAccessible = true }.get(vehicle)
    } catch (_: Throwable) {
        vehicle.javaClass.getDeclaredField("capacitykWh").also { it.isAccessible = true }.get(vehicle)
    }) {
        is BigDecimal -> v.toDouble()
        is Number -> v.toDouble()
        else -> error("capacityKWh/capacitykWh trebuie să fie număr")
    }

    val whPer100 = when (val c = try {
        vehicle.javaClass.getDeclaredField("consumptionWhPer100km").also { it.isAccessible = true }.get(vehicle)
    } catch (_: Throwable) {
        error("VehicleProfile trebuie să aibă consumptionWhPer100km")
    }) {
        is BigDecimal -> c.toDouble()
        is Number -> c.toDouble()
        else -> error("consumptionWhPer100km trebuie să fie număr")
    }

    // factor mic în funcție de viteză (exemplu simplu)
    val speedFactor = when {
        speedKmh < 40.0 -> 0.85
        speedKmh < 90.0 -> 1.00
        speedKmh < 120.0 -> 1.15
        else -> 1.30
    }

    val usableKWh = capKWh * (energy.socPercent / 100.0)
    val whPerKm = (whPer100 / 100.0) * speedFactor
    return if (whPerKm > 0) (usableKWh * 1000.0) / whPerKm else 0.0
}
