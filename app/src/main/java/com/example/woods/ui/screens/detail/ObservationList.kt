package com.example.woods.ui.screens.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.woods.data.model.Observation
import com.example.woods.data.model.ObservationLocation
import java.text.DateFormat
import java.util.Date

data class ObservationListState(
    val items: List<Observation> = emptyList(),
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val pendingDelete: Observation? = null,
    val deletingId: Long? = null,
    val deleteError: String? = null,
    val actionMessage: String? = null
)

@Composable
fun ObservationListHeader(state: ObservationListState, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Mis observaciones de esta solución", style = MaterialTheme.typography.titleLarge)
        Text("Se guardan en este dispositivo y permanecen al cerrar la aplicación.", style = MaterialTheme.typography.bodySmall)
        when {
            state.isLoading -> Text("Cargando observaciones…")
            state.loadError != null -> {
                Text(state.loadError, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onRetry) { Text("Reintentar carga") }
            }
            state.items.isEmpty() -> Text("Todavía no tienes observaciones guardadas en esta ficha.")
        }
        state.deleteError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.actionMessage?.let {
            Text(it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun ObservationCard(observation: Observation, canDelete: Boolean, onDelete: () -> Unit,
                    modifier: Modifier = Modifier) {
    val date = remember(observation.createdAt) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(observation.createdAt))
    }
    OutlinedCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(observation.title, style = MaterialTheme.typography.titleMedium)
            Text(date, style = MaterialTheme.typography.bodySmall)
            Text(observation.notes)
            observation.photoPath?.let { ObservationPhoto(it, "Foto de ${observation.title}") }
            ObservationLocation.fromOrNull(observation.latitude, observation.longitude,
                observation.locationAccuracyMeters)?.let { ObservationLocationSummary(it) }
            TextButton(onClick = onDelete, enabled = canDelete) { Text("Eliminar observación") }
        }
    }
}

@Composable
fun ObservationDeleteDialog(state: ObservationListState, onCancel: () -> Unit, onConfirm: () -> Unit) {
    val observation = state.pendingDelete ?: return
    val deleting = state.deletingId != null
    AlertDialog(
        onDismissRequest = { if (!deleting) onCancel() },
        title = { Text("¿Eliminar observación?") },
        text = { Text("Se eliminará «${observation.title}» de este dispositivo. Esta acción no se puede deshacer.") },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !deleting) {
                Text(if (deleting) "Eliminando…" else "Eliminar")
            }
        },
        dismissButton = { TextButton(onClick = onCancel, enabled = !deleting) { Text("Cancelar") } }
    )
}
