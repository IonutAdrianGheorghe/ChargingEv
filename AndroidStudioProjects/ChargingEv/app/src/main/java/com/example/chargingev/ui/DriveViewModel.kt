package com.example.chargingev.ui

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.maps.model.LatLng
import com.example.chargingev.domain.VehicleProfile
import com.example.chargingev.domain.EnergyState
import com.example.chargingev.util.routeKmForPoint
import com.example.chargingev.util.rangeKm
import java.math.BigDecimal
import kotlin.math.max
import kotlin.math.min

data class DriveLiveState(
    val location: LatLng? = null,
    val speedKmh: Double = 0.0,
    val socPercent: Double = 0.0,
    val currentKm: Double = 0.0
)

class DriveViewModel(app: Application) : AndroidViewModel(app) {

    private val fused: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(app)

    private val _live = MutableLiveData(DriveLiveState())
    val live: LiveData<DriveLiveState> = _live

    // datele de intrare pentru sesiunea curentă
    private lateinit var route: List<LatLng>
    private lateinit var cumKm: DoubleArray
    private lateinit var vehicle: VehicleProfile
    private lateinit var energyStart: EnergyState

    // memorie pentru derivări
    private var lastLoc: Location? = null
    private var lastTs: Long = 0L

    fun start(
        vehicle: VehicleProfile,
        energyStart: EnergyState,
        route: List<LatLng>,
        cumKm: DoubleArray
    ) {
        this.vehicle = vehicle
        this.energyStart = energyStart
        this.route = route
        this.cumKm = cumKm

        _live.value = _live.value?.copy(socPercent = energyStart.socPercent)
        startLocation()
    }

    fun stop() {
        fused.removeLocationUpdates(callback)
    }

    // ---------------- location tracking ----------------

    private val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val loc = result.lastLocation ?: return
            onNewLocation(loc)
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLocation() {
        // ai deja runtime permission flow în aplicație; aici doar chemăm API-ul
        val req = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            /* intervalMillis = */ 1000L
        )
            .setMinUpdateDistanceMeters(2f)
            .build()

        fused.requestLocationUpdates(req, callback, Looper.getMainLooper())
    }

    private fun onNewLocation(loc: Location) {
        val now = System.currentTimeMillis()
        val prev = lastLoc
        val dtH = if (prev != null) (now - lastTs) / 3600000.0 else 0.0
        lastLoc = loc
        lastTs = now

        // poziție și viteză
        val p = LatLng(loc.latitude, loc.longitude)
        val speedKmh =
            (loc.speed.toDouble() * 3.6).coerceAtLeast(0.0) // speed în m/s -> km/h

        // km curent pe traseu
        val currentKm = routeKmForPoint(p, route, cumKm)

        // estimăm evoluția SOC în acest interval (dacă avem mișcare)
        val socPrevious = _live.value?.socPercent ?: energyStart.socPercent
        val newSoc = if (dtH > 0.0 && speedKmh > 0.1) {
            // km parcurși în interval
            val dKm = speedKmh * dtH
            estimateSocAfter(dKm, speedKmh, socPrevious)
        } else {
            socPrevious
        }

        _live.value = DriveLiveState(
            location = p,
            speedKmh = speedKmh,
            socPercent = newSoc,
            currentKm = currentKm
        )
    }

    // ---------------- energy model helpers ----------------

    /**
     * Calculează SOC după ce parcurgi dKm cu o viteză medie speedKmh.
     *  - suportă vehiculele definite cu Double sau BigDecimal
     *  - suportă denumirile capacityKWh / capacitykWh
     */
    private fun estimateSocAfter(dKm: Double, speedKmh: Double, socPercent: Double): Double {
        val baseWhPerKm = normalizedConsumptionWhPer100km(vehicle) / 100.0

        // factorizăm puțin consumul după viteză (exemplu simplu)
        val speedFactor = when {
            speedKmh < 40.0 -> 0.85
            speedKmh < 90.0 -> 1.00
            speedKmh < 120.0 -> 1.15
            else -> 1.30
        }
        val whUsed = baseWhPerKm * speedFactor * dKm

        val capacityWh = normalizedCapacityKWh(vehicle) * 1000.0
        val usedSocPct = (whUsed / capacityWh) * 100.0

        val newSoc = socPercent - usedSocPct
        return newSoc.coerceIn(0.0, 100.0)
    }

    /**
     * Extrage consumul (Wh/100km) ca Double, indiferent dacă în model e Double sau BigDecimal.
     * Schimbă „consumptionWhPer100km” mai jos dacă ai nume diferit în VehicleProfile.
     */
    private fun normalizedConsumptionWhPer100km(veh: VehicleProfile): Double {
        // dacă ai nume diferit, modifică aici:
        val any = try {
            veh.javaClass.getDeclaredField("consumptionWhPer100km").also { it.isAccessible = true }.get(veh)
        } catch (_: Throwable) {
            error("VehicleProfile trebuie să aibă câmpul consumptionWhPer100km (Double/BigDecimal)")
        }
        return when (any) {
            is BigDecimal -> any.toDouble()
            is Number -> any.toDouble()
            else -> error("consumptionWhPer100km trebuie să fie număr")
        }
    }

    /**
     * Extrage capacitatea (kWh) ca Double, acceptă „capacityKWh” sau „capacitykWh”
     * și tipuri Number/BigDecimal.
     */
    private fun normalizedCapacityKWh(veh: VehicleProfile): Double {
        val any = try {
            veh.javaClass.getDeclaredField("capacityKWh").also { it.isAccessible = true }.get(veh)
        } catch (_: Throwable) {
            veh.javaClass.getDeclaredField("capacitykWh").also { it.isAccessible = true }.get(veh)
        }
        return when (any) {
            is BigDecimal -> any.toDouble()
            is Number -> any.toDouble()
            else -> error("capacityKWh/capacitykWh trebuie să fie număr")
        }
    }

    override fun onCleared() {
        super.onCleared()
        fused.removeLocationUpdates(callback)
    }
}
