package com.example.chargingev

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.chargingev.ui.RouteMapScreen
import com.example.chargingev.domain.VehicleProfile
import com.example.chargingev.domain.EnergyState
import com.google.android.gms.maps.model.LatLng

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Exemplu de start: București → Cluj.
        // Poți schimba cu ce vrei sau poți citi din UI ulterior.
        val origin = LatLng(44.4268, 26.1025)   // București
        val dest   = LatLng(46.7704, 23.5914)   // Cluj-Napoca

        // Profil vehicul + energie curentă (exemple)
        val vehicle = VehicleProfile(
            capacityKWh = 64.0,           // capacitatea bateriei
            consumptionKWhPer100km = 17.0 // consum mediu
        )
        val energy = EnergyState(
            socPercent = 70.0             // 70% baterie
        )

        // Cheia pentru Google Directions API
        // Recomandat să fie în build.gradle: buildConfigField("String","GOOGLE_MAPS_KEY","\"CHEIA_TA\"")
        val googleKey = BuildConfig.GOOGLE_MAPS_KEY

        setContent {
            RouteMapScreen(
                origin = origin,
                dest = dest,
                googleKey = googleKey,
                vehicle = vehicle,
                energy = energy
            )
        }
    }
}
