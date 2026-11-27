package com.example.woods.data.repository

import com.example.woods.data.remote.CambioContrasena
import com.example.woods.data.remote.CambioPerfil
import com.example.woods.data.remote.Lugar
import com.example.woods.data.remote.Credenciales
import com.example.woods.data.remote.Registro
import com.example.woods.data.remote.UsuariosApi
import java.io.IOException

class UsuariosRepository(private val api: UsuariosApi?) {
    suspend fun iniciarSesion(correo: String, contrasena: String) =
        servicio().iniciarSesion(Credenciales(correo.trim(), contrasena))

    suspend fun registrar(nombre: String, correo: String, contrasena: String, lugar: Lugar, foto: String?) =
        servicio().registrar(Registro(nombre.trim(), correo.trim(), contrasena, lugar, foto))

    suspend fun perfil(token: String) =
        servicio().perfil("Bearer $token")

    suspend fun actualizarPerfil(token: String, nombre: String, lugar: Lugar, foto: String?) =
        servicio().actualizarPerfil("Bearer $token", CambioPerfil(nombre.trim(), lugar, foto))

    suspend fun cambiarContrasena(token: String, cambio: CambioContrasena) =
        servicio().cambiarContrasena("Bearer $token", cambio)

    suspend fun cerrarSesion(token: String) =
        servicio().cerrarSesion("Bearer $token")

    private fun servicio(): UsuariosApi = api ?: throw ApiSinConfigurar()
}

class ApiSinConfigurar : IOException()
