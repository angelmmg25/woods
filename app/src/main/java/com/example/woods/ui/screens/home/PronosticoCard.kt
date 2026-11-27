package com.example.woods.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun PronosticoCard(lugar: String, estado: EstadoPronostico, onConsultar: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    var pronosticoVisible by rememberSaveable(lugar) { mutableStateOf(true) }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Clima para trabajos al aire libre", style = MaterialTheme.typography.titleMedium)
            Text(lugar)
            if (!pronosticoVisible && estado != EstadoPronostico.Inicial) {
                OutlinedButton(onClick = { pronosticoVisible = true }) {
                    Text("Mostrar pronóstico")
                }
                return@Column
            }
            when (estado) {
                EstadoPronostico.Inicial -> OutlinedButton(onClick = {
                    pronosticoVisible = true
                    onConsultar()
                }) { Text("Consultar pronóstico") }
                EstadoPronostico.Cargando -> {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("Consultando pronóstico…")
                }
                is EstadoPronostico.Disponible -> {
                    estado.dias.forEach { dia ->
                        Text(dia.fecha, style = MaterialTheme.typography.titleSmall)
                        Text("Temperatura máxima: ${dia.temperaturaMaxima?.let { "${it.roundToInt()} °C" } ?: "Sin datos"}")
                        Text("Probabilidad máxima de precipitación: ${dia.probabilidadPrecipitacion?.let { "$it %" } ?: "Sin datos"}")
                        Text("Viento máximo: ${dia.vientoMaximo?.let { "${it.roundToInt()} km/h" } ?: "Sin datos"}")
                    }
                    TextButton(onClick = { uriHandler.openUri("https://open-meteo.com/") }) {
                        Text("Datos de Open-Meteo")
                    }
                    OutlinedButton(onClick = onConsultar) { Text("Actualizar pronóstico") }
                }
                EstadoPronostico.Error -> {
                    Text("No pudimos cargar el pronóstico.", color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = onConsultar) { Text("Reintentar") }
                }
            }
            if (estado is EstadoPronostico.Disponible || estado == EstadoPronostico.Error) {
                TextButton(onClick = { pronosticoVisible = false }) {
                    Text("Ocultar pronóstico")
                }
            }
        }
    }
}
