package com.example.woods.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST

data class Lugar(
    val id: Long,
    val ciudad: String,
    val pais: String,
    val codigoPais: String,
    val region: String?,
    val latitud: Double,
    val longitud: Double
) : java.io.Serializable {
    val etiqueta get() = listOfNotNull(ciudad, region?.takeIf { it.isNotBlank() }, pais).joinToString(", ")
}

data class Perfil(
    val id: String,
    val nombre: String,
    val correo: String,
    val lugar: Lugar? = null,
    val foto: String? = null
)
data class Sesion(val token: String, val perfil: Perfil)
data class Registro(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val lugar: Lugar,
    val foto: String?
)
data class Credenciales(val correo: String, val contrasena: String)
data class CambioPerfil(val nombre: String, val lugar: Lugar?, val foto: String?)
data class CambioContrasena(val actual: String, val nueva: String, val confirmacion: String)

interface UsuariosApi {
    @POST("api/auth/registro")
    suspend fun registrar(@Body registro: Registro): Sesion

    @POST("api/auth/login")
    suspend fun iniciarSesion(@Body credenciales: Credenciales): Sesion

    @GET("api/usuarios/me")
    suspend fun perfil(@Header("Authorization") autorizacion: String): Perfil

    @PATCH("api/usuarios/me")
    suspend fun actualizarPerfil(
        @Header("Authorization") autorizacion: String,
        @Body cambio: CambioPerfil
    ): Perfil

    @PATCH("api/usuarios/me/contrasena")
    suspend fun cambiarContrasena(
        @Header("Authorization") autorizacion: String,
        @Body cambio: CambioContrasena
    )

    @POST("api/auth/logout")
    suspend fun cerrarSesion(@Header("Authorization") autorizacion: String)

    companion object {
        fun crear(url: String): UsuariosApi =
            Retrofit.Builder()
                .baseUrl(url)
                .client(OkHttpClient.Builder().followRedirects(false).followSslRedirects(false).build())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(UsuariosApi::class.java)
    }
}
