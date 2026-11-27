package com.example.woods.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun pronostico(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("timezone") zonaHoraria: String,
        @Query("forecast_days") dias: Int,
        @Query("daily") variables: String
    ): RespuestaPronostico

    companion object {
        fun crear(): OpenMeteoApi =
            Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OpenMeteoApi::class.java)
    }
}

data class RespuestaPronostico(val daily: PronosticoDiario?)

data class PronosticoDiario(
    val time: List<String>?,
    @SerializedName("temperature_2m_max") val temperaturaMaxima: List<Double?>?,
    @SerializedName("precipitation_probability_max") val probabilidadPrecipitacion: List<Int?>?,
    @SerializedName("wind_speed_10m_max") val vientoMaximo: List<Double?>?
)


interface GeocodingApi {
    @GET("v1/search")
    suspend fun buscar(
        @Query("name") ciudad: String,
        @Query("countryCode") codigoPais: String,
        @Query("language") idioma: String = "es",
        @Query("count") limite: Int = 100
    ): RespuestaCiudades

    companion object {
        fun crear(): GeocodingApi =
            Retrofit.Builder()
                .baseUrl("https://geocoding-api.open-meteo.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(GeocodingApi::class.java)
    }
}

data class RespuestaCiudades(val results: List<CiudadEncontrada>?)

data class CiudadEncontrada(
    val id: Long,
    val name: String?,
    @SerializedName("country_code") val codigoPais: String?,
    @SerializedName("feature_code") val tipo: String?,
    val admin1: String?,
    val admin2: String?,
    val admin3: String?,
    val admin4: String?,
    val latitude: Double?,
    val longitude: Double?
)
