package com.example.woods

import com.example.woods.data.remote.CambioContrasena
import com.example.woods.data.remote.CambioPerfil
import com.example.woods.data.remote.Lugar
import com.example.woods.data.remote.Credenciales
import com.example.woods.data.remote.Perfil
import com.example.woods.data.remote.Registro
import com.example.woods.data.remote.Sesion
import com.example.woods.data.remote.UsuariosApi
import com.example.woods.data.repository.ApiSinConfigurar
import com.example.woods.data.repository.UsuariosRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UsuariosRepositoryTest {
    private val lugar = Lugar(3868626, "Valdivia", "Chile", "CL", "Los Ríos", -39.81, -73.25)

    @Test
    fun loginLimpiaCorreoPeroConservaContrasena() {
        val api = FakeApi()
        val sesion = runBlocking { UsuariosRepository(api).iniciarSesion(" demo@example.com ", " clave larga ") }
        assertEquals(Credenciales("demo@example.com", " clave larga "), api.credenciales)
        assertEquals("token-demo", sesion.token)
    }

    @Test
    fun perfilEnviaTokenYActualizaLosDatos() {
        val api = FakeApi()
        val repository = UsuariosRepository(api)
        val perfil = runBlocking { repository.actualizarPerfil("token-demo", " Woods Demo ", lugar, "foto") }
        assertEquals("Bearer token-demo", api.autorizacion)
        assertEquals("Woods Demo", perfil.nombre)
        assertEquals(lugar, perfil.lugar)
        assertEquals("foto", perfil.foto)
    }

    @Test
    fun altaEnviaLugarYContrasenaSinAlterar() {
        val api = FakeApi()
        runBlocking { UsuariosRepository(api).registrar(" Demo ", " demo@example.com ", " clave larga ", lugar, null) }
        assertEquals(Registro("Demo", "demo@example.com", " clave larga ", lugar, null), api.alta)
    }

    @Test
    fun cambioDeContrasenaEnviaConfirmacionYConservaEspacios() {
        val api = FakeApi()
        val cambio = CambioContrasena(" mi clave ", " clave nueva ", " clave nueva ")
        runBlocking { UsuariosRepository(api).cambiarContrasena("token-demo", cambio) }
        assertEquals("Bearer token-demo", api.autorizacion)
        assertEquals(cambio, api.contrasena)
    }

    @Test
    fun loginInformaCuandoFaltaLaApi() {
        assertThrows(ApiSinConfigurar::class.java) {
            runBlocking { UsuariosRepository(null).iniciarSesion("demo@example.com", "clave larga") }
        }
    }

    private class FakeApi : UsuariosApi {
        private val perfil = Perfil("1", "Demo", "demo@example.com")
        var credenciales: Credenciales? = null
        var autorizacion: String? = null

        var alta: Registro? = null
        var contrasena: CambioContrasena? = null

        override suspend fun registrar(registro: Registro): Sesion {
            alta = registro
            return Sesion("token-demo", perfil.copy(lugar = registro.lugar, foto = registro.foto))
        }

        override suspend fun iniciarSesion(credenciales: Credenciales): Sesion {
            this.credenciales = credenciales
            return Sesion("token-demo", perfil)
        }

        override suspend fun perfil(autorizacion: String) = perfil

        override suspend fun actualizarPerfil(autorizacion: String, cambio: CambioPerfil): Perfil {
            this.autorizacion = autorizacion
            return perfil.copy(nombre = cambio.nombre, lugar = cambio.lugar, foto = cambio.foto)
        }

        override suspend fun cambiarContrasena(autorizacion: String, cambio: CambioContrasena) {
            this.autorizacion = autorizacion
            contrasena = cambio
        }

        override suspend fun cerrarSesion(autorizacion: String) = Unit
    }
}
