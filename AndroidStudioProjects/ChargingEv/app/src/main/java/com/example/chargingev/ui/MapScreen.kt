package com.example.chargingev.ui

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.chargingev.BuildConfig
import com.example.chargingev.data.OcmApi
import com.example.chargingev.data.OcmPoiDto
import com.example.chargingev.data.OcmService
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import kotlin.math.cos

@Composable
fun MapScreen() {
    val context = LocalContext.current

    val bucharest = LatLng(44.4268, 26.1025)
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(bucharest, 12f)
    }

    var stations by remember { mutableStateOf<List<OcmPoiDto>>(emptyList()) }
    var selected by remember { mutableStateOf<OcmPoiDto?>(null) }
    val scope = rememberCoroutineScope()

    val api = remember {
        val logger = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder().addInterceptor(logger).build()
        Retrofit.Builder()
            .baseUrl("https://api.openchargemap.io/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(OcmApi::class.java)
    }

    Box(Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camera
        ) {
            // marker de test (doar ca să confirmăm UI-ul)
            Marker(
                state = MarkerState(bucharest),
                title = "TEST marker"
            )

            stations.forEach { s ->
                Marker(
                    state = MarkerState(LatLng(s.address.lat, s.address.lon)),
                    title = s.address.title ?: "Stație",
                    snippet = s.connections.mapNotNull { it.powerKw }.maxOrNull()?.let { "până la $it kW" },
                    onClick = {
                        selected = s      // reținem stația selectată
                        false             // lasă info window-ul implicit să se afișeze
                    }
                )
            }
        }

        // buton "Caută aici" (sus-dreapta)
        Row(Modifier.fillMaxWidth().padding(12.dp)) {
            Spacer(Modifier.weight(1f))
            Button(onClick = {
                scope.launch {
                    try {
                        // TEST: București, rază mare, fără cheie
                        val list = OcmService.api.getPoi(
                            lat = 44.4268,
                            lon = 26.1025,
                            radiusKm = 20.0,
                            apiKey = BuildConfig.OCM_API_KEY   // păstrăm și în query
                        )
                        Log.d("OCM", "Loaded ${list.size} stations")
                        stations = list
                        android.widget.Toast.makeText(context, "Stații: ${list.size}", android.widget.Toast.LENGTH_SHORT).show()
                    } catch (t: Throwable) {
                        Log.e("OCM", "Fetch failed", t)
                        android.widget.Toast.makeText(context, "Eroare: ${t.message}", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
            }) { Text("Caută aici") }
        }

        // buton "Navighează" (apare după ce atingi un marker)
        selected?.let { s ->
            Row(Modifier.fillMaxWidth().padding(12.dp).padding(top = 56.dp)) {
                Spacer(Modifier.weight(1f))
                Button(onClick = {
                    val lat = s.address.lat
                    val lon = s.address.lon
                    val uri = Uri.parse("google.navigation:q=$lat,$lon")
                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                        setPackage("com.google.android.apps.maps")
                    }
                    context.startActivity(intent)
                }) { Text("Navighează") }
            }
        }
    }
}

private fun approxRadiusKm(bounds: LatLngBounds?): Double {
    bounds ?: return 5.0
    val c = bounds.center
    val east = bounds.northeast
    val metersPerDegLon = 111_320 * cos(Math.toRadians(c.latitude))
    val dx = (east.longitude - c.longitude) * metersPerDegLon
    return (dx.coerceAtLeast(500.0)) / 1000.0
}
