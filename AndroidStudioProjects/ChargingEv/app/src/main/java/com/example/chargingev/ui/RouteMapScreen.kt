package com.example.chargingev.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.example.chargingev.domain.VehicleProfile
import com.example.chargingev.domain.EnergyState
import com.example.chargingev.data.OcmPoiDto
import com.example.chargingev.data.GoogleService
import com.example.chargingev.util.decodePolyline
import com.example.chargingev.util.samplePolyline
import com.example.chargingev.util.cumulativeKm
import com.example.chargingev.util.routeKmForPoint
import com.example.chargingev.util.nextStationAhead
import com.example.chargingev.util.rangeKm
import com.example.chargingev.data.fetchChargersAlongRoute
import com.example.chargingev.util.RouteStation

@Composable
fun RouteMapScreen(
    origin: LatLng,
    dest: LatLng,
    googleKey: String,
    vehicle: VehicleProfile,
    energy: EnergyState,
) {
    val context = LocalContext.current

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(origin, 6f)
    }

    var route by remember { mutableStateOf<List<LatLng>>(emptyList()) }
    var stations by remember { mutableStateOf<List<OcmPoiDto>>(emptyList()) }
    var next by remember { mutableStateOf<RouteStation?>(null) }

    // 1) ia direcțiile și decodează polyline
    LaunchedEffect(origin, dest, googleKey) {
        try {
            val dir = GoogleService.directions.getRoute(
                origin = "${origin.latitude},${origin.longitude}",
                destination = "${dest.latitude},${dest.longitude}",
                key = googleKey
            )
            val poly = dir.routes.firstOrNull()?.overview_polyline?.points.orEmpty()
            route = if (poly.isNotEmpty()) decodePolyline(poly) else emptyList()

            if (route.isNotEmpty()) {
                // 2) eșantionează puncte pe rută și caută stații OCM în jur
                val samples = samplePolyline(route, everyKm = 12.0)
                stations = fetchChargersAlongRoute(samples, radiusKm = 10.0)

                // 3) calculează „următoarea stație din față” relativ la poziția de start
                val cum = cumulativeKm(route)
                val currentKm = routeKmForPoint(origin, route, cum)
                 next = nextStationAhead(route, cum, stations, currentKm)
            }
        } catch (t: Throwable) {
            Toast
                .makeText(context, "Directions/OCM failed: ${t.message}", Toast.LENGTH_LONG)
                .show()
        }
    }

    // 4) autonomie estimată – aici am pus explicit speedKmh (corectarea erorii tale)
    //    Dacă vrei, fă-l parametru sau ia-l din DriveViewModel în timp real
    val speedKmh = 90.0
    val autonomyKm by remember(vehicle, energy, route) {
        mutableStateOf(rangeKm(vehicle, energy, speedKmh))
    }

    // distanța până la următoarea stație (dacă există)
    val distToNextKm by remember(next, route, origin) {
        mutableStateOf(
            next?.let { nxt ->
                val cum = cumulativeKm(route)
                val currentKm = routeKmForPoint(origin, route, cum)
                (nxt.routeKm - currentKm).coerceAtLeast(0.0)
            } ?: 0.0
        )
    }

    Box(Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = false),
            uiSettings = MapUiSettings(zoomControlsEnabled = true)
        ) {
            // marker start / dest
            Marker(
                state = MarkerState(position = origin),
                title = "Start"
            )
            Marker(
                state = MarkerState(position = dest),
                title = "Destinație"
            )

            // polyline traseu
            if (route.isNotEmpty()) {
                Polyline(
                    points = route,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // marker stație următoare (dacă există)
            next?.let { nxt ->
                Marker(
                    state = MarkerState(LatLng(nxt.poi.address.lat, nxt.poi.address.lon)),
                    title = nxt.poi.address.title ?: "Stație",
                    snippet = "≈ ${"%.1f".format(distToNextKm)} km până la ea"
                )
            }
        }

        // (opțional) un mic status text; poți muta într-un Card frumos
        if (next != null && autonomyKm > 0.0) {
            androidx.compose.material3.Text(
                text = "Autonomie estimată: ${"%.0f".format(autonomyKm)} km • Distanță până la următoarea: ${"%.1f".format(distToNextKm)} km",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/** Mic DTO local pentru stația următoare de pe traseu */
data class RouteStation(
    val poi: OcmPoiDto,
    val routeKm: Double
)
