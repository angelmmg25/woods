package com.example.woods.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.woods.data.model.ObservationLocation
import java.util.Locale

@Composable
fun ObservationLocationSummary(location: ObservationLocation) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Ubicación adjunta", style = MaterialTheme.typography.titleSmall)
        Text(String.format(Locale.getDefault(), "Latitud: %.5f · Longitud: %.5f",
            location.latitude, location.longitude), style = MaterialTheme.typography.bodySmall)
        location.accuracyMeters?.let {
            Text(String.format(Locale.getDefault(), "Precisión estimada: ±%.0f m", it),
                style = MaterialTheme.typography.bodySmall)
        }
    }
}
