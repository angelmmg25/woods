package com.example.woods

import com.example.woods.data.remote.GeocodingApi
import com.example.woods.data.remote.Lugar
import com.example.woods.data.remote.OpenMeteoApi
import com.example.woods.data.repository.DiaPronosticado
import com.example.woods.data.repository.PronosticoRepository
import java.io.IOException
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PronosticoRepositoryTest {
    private val lugar = Lugar(3868626, "Valdivia", "Chile", "CL", "Los Ríos", -39.81, -73.25)

    @Test
    fun solicitaDosDiasConLasCoordenadasDelPerfilYConvierteLaRespuesta() {
        val consulta = AtomicReference<Map<String, String?>>()
        conRespuesta(
            """
            {"daily":{
              "time":["2026-11-27","2026-11-28"],
              "temperature_2m_max":[24.5,27.0],
              "precipitation_probability_max":[8,null],
              "wind_speed_10m_max":[9.2,11.3]
            }}
            """.trimIndent(),
            consulta
        ) { repository ->
            val dias = runBlocking { repository.paraLugar(lugar) }

            assertEquals(listOf(
                DiaPronosticado("2026-11-27", 24.5, 8, 9.2),
                DiaPronosticado("2026-11-28", 27.0, null, 11.3)
            ), dias)
            assertEquals(mapOf(
                "latitude" to "-39.81",
                "longitude" to "-73.25",
                "timezone" to "auto",
                "forecast_days" to "2",
                "daily" to "temperature_2m_max,precipitation_probability_max,wind_speed_10m_max"
            ), consulta.get())
        }
    }

    @Test
    fun informaCuandoLaRespuestaNoContieneFechas() {
        conRespuesta("""{"daily": {"time":[]}}""") { repository ->
            assertThrows(IOException::class.java) { runBlocking { repository.paraLugar(lugar) } }
        }
    }

    @Test
    fun distingueCiudadesHomonimasYFiltraPorPais() {
        val consulta = AtomicReference<Map<String, String?>>()
        conRespuesta(
            """
            {"results":[
              {"id":1,"name":"Springfield","country_code":"US","feature_code":"PPLA2","admin1":"Misuri","latitude":37.21,"longitude":-93.30},
              {"id":2,"name":"Springfield","country_code":"US","feature_code":"PPLA","admin1":"Illinois","latitude":39.80,"longitude":-89.64},
              {"id":3,"name":"Springfield","country_code":"CA","feature_code":"PPL","latitude":49.93,"longitude":-96.85},
              {"id":4,"name":"Springfield","country_code":"US","feature_code":"LCTY","latitude":50,"longitude":-90}
            ]}
            """.trimIndent(),
            consulta,
            "/v1/search"
        ) { repository ->
            val hallazgos = runBlocking { repository.buscarCiudades(" Springfield ", "US", "Estados Unidos") }
            assertEquals(listOf(1L, 2L), hallazgos.map(Lugar::id))
            assertEquals(listOf("Misuri", "Illinois"), hallazgos.map(Lugar::region))
            assertEquals(-89.64, hallazgos[1].longitud, 0.0)
            assertEquals(mapOf("name" to "Springfield", "countryCode" to "US", "language" to "es", "count" to "100"),
                consulta.get())
        }
    }

    private fun conRespuesta(
        cuerpo: String,
        consulta: AtomicReference<Map<String, String?>> = AtomicReference(),
        ruta: String = "/v1/forecast",
        probar: (PronosticoRepository) -> Unit
    ) {
        val cliente = OkHttpClient.Builder()
            .addInterceptor { cadena ->
                val solicitud = cadena.request()
                assertEquals("GET", solicitud.method)
                assertEquals(ruta, solicitud.url.encodedPath)
                consulta.set(
                    solicitud.url.queryParameterNames.associateWith { nombre ->
                        solicitud.url.queryParameter(nombre)
                    }
                )
                Response.Builder()
                    .request(solicitud)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(cuerpo.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        try {
            val retrofit = Retrofit.Builder()
                .baseUrl("https://example.invalid/")
                .client(cliente)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            probar(PronosticoRepository(retrofit.create(OpenMeteoApi::class.java), retrofit.create(GeocodingApi::class.java)))
        } finally {
            cliente.dispatcher.executorService.shutdown()
        }
    }
}
