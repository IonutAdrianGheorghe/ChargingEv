package com.example.chargingev.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

import com.example.chargingev.util.NextStopInfo   // ← dacă pachetul e altul, ajustează importul

// Ecranul “condus”: baterie, viteză, următoarea stație sugerată
@Composable
fun DriveScreen(
    soc: Double,
    rangeKm: Double,
    speed: Double,
    nextStop: NextStopInfo?
) {
    Column(
        modifier = Modifier
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BatteryCard(soc = soc, rangeKm = rangeKm)
        SpeedCard(speed = speed)
        NextStopCard(stop = nextStop)
    }
}

@Composable
fun BatteryCard(soc: Double, rangeKm: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Baterie", style = MaterialTheme.typography.titleMedium)
                Text("${soc.toInt()}%", style = MaterialTheme.typography.displaySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Autonomie", style = MaterialTheme.typography.titleMedium)
                Text("${rangeKm.toInt()} km", style = MaterialTheme.typography.displaySmall)
            }
        }
    }
}

@Composable
fun SpeedCard(speed: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Viteză", style = MaterialTheme.typography.titleMedium)
            Text("${speed.toInt()} km/h", style = MaterialTheme.typography.displaySmall)
        }
    }
}

@Composable
fun NextStopCard(stop: NextStopInfo?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Următoarea stație", style = MaterialTheme.typography.titleMedium)

            if (stop == null) {
                Text("Nicio stație necesară în raza curentă.")
            } else {
                Text(stop.poi.address.title ?: "Stație")
                Spacer(Modifier.height(4.dp))
                Text("Distanță: ${"%.1f".format(stop.kmToStop)} km")
                Text("Timp: ~${stop.etaMinutes} min")
                Text("SOC la sosire: ${stop.socAtArrival.toInt()}%")
            }
        }
    }
}
