package com.example.woods.data.repository

import com.example.woods.data.remote.GeocodingApi
import com.example.woods.data.remote.Lugar
import com.example.woods.data.remote.OpenMeteoApi
import java.io.IOException

data class DiaPronosticado(
    val fecha: String,
    val temperaturaMaxima: Double?,
    val probabilidadPrecipitacion: Int?,
    val vientoMaximo: Double?
)

class PronosticoRepository(
    private val api: OpenMeteoApi,
    private val geocoding: GeocodingApi = GeocodingApi.crear()
) {
    suspend fun buscarCiudades(ciudad: String, codigoPais: String, pais: String): List<Lugar> =
        geocoding.buscar(ciudad.trim(), codigoPais).results.orEmpty().mapNotNull { resultado ->
            val nombre = resultado.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val latitud = resultado.latitude ?: return@mapNotNull null
            val longitud = resultado.longitude ?: return@mapNotNull null
            if (resultado.id <= 0 || resultado.codigoPais != codigoPais ||
                resultado.tipo?.startsWith("PPL") != true ||
                latitud !in -90.0..90.0 || longitud !in -180.0..180.0) return@mapNotNull null

            val region = listOfNotNull(resultado.admin4, resultado.admin3, resultado.admin2, resultado.admin1)
                .filter { it.isNotBlank() && !it.equals(nombre, ignoreCase = true) }
                .distinct().joinToString(", ").takeIf { it.isNotEmpty() }
            Lugar(resultado.id, nombre, pais, codigoPais, region, latitud, longitud)
        }.distinctBy(Lugar::id)

    suspend fun paraLugar(lugar: Lugar): List<DiaPronosticado> {
        val diarios = api.pronostico(
            latitud = lugar.latitud,
            longitud = lugar.longitud,
            zonaHoraria = "auto",
            dias = 2,
            variables = "temperature_2m_max,precipitation_probability_max,wind_speed_10m_max"
        ).daily ?: throw IOException("Falta el pronóstico diario.")

        val fechas = diarios.time.orEmpty()
        if (fechas.isEmpty()) throw IOException("El pronóstico llegó sin fechas.")
        return fechas.mapIndexed { indice, fecha ->
            DiaPronosticado(
                fecha,
                diarios.temperaturaMaxima?.getOrNull(indice),
                diarios.probabilidadPrecipitacion?.getOrNull(indice),
                diarios.vientoMaximo?.getOrNull(indice)
            )
        }
    }
}
