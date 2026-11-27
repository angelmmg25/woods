package com.example.woods.ui.screens.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.woods.data.remote.CambioContrasena
import com.example.woods.data.remote.Lugar
import com.example.woods.data.remote.Sesion
import com.example.woods.data.repository.ApiSinConfigurar
import com.example.woods.data.repository.UsuariosRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class AccountState(
    val session: Sesion? = null,
    val busy: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null
)

class AccountViewModel(private val repository: UsuariosRepository) : ViewModel() {
    private val state = MutableStateFlow(AccountState())
    val uiState = state.asStateFlow()

    fun iniciarSesion(correo: String, contrasena: String) = enviar {
        repository.iniciarSesion(correo, contrasena)
    }

    fun registrar(nombre: String, correo: String, contrasena: String, lugar: Lugar, foto: String?) = enviar {
        repository.registrar(nombre, correo, contrasena, lugar, foto)
    }

    fun cargarPerfil() {
        val session = state.value.session ?: return
        enviar { session.copy(perfil = repository.perfil(session.token)) }
    }

    fun actualizarPerfil(nombre: String, lugar: Lugar, foto: String?) {
        val session = state.value.session ?: return
        enviar(mensaje = "Perfil guardado.") {
            session.copy(perfil = repository.actualizarPerfil(session.token, nombre, lugar, foto))
        }
    }

    fun cambiarContrasena(actual: String, nueva: String, confirmacion: String) {
        val session = state.value.session ?: return
        enviar(mensaje = "Contraseña actualizada.") {
            repository.cambiarContrasena(session.token, CambioContrasena(actual, nueva, confirmacion))
            session
        }
    }

    fun cerrarSesion() {
        val session = state.value.session ?: return
        enviar {
            try {
                repository.cerrarSesion(session.token)
            } catch (exception: HttpException) {
                if (exception.code() != 401) throw exception
            }
            null
        }
    }

    fun limpiarError() {
        state.value = state.value.copy(error = null, mensaje = null)
    }

    private fun enviar(mensaje: String? = null, accion: suspend () -> Sesion?) {
        val actual = state.value
        if (actual.busy) return
        state.value = actual.copy(busy = true, error = null, mensaje = null)
        viewModelScope.launch {
            state.value = try {
                AccountState(session = accion(), mensaje = mensaje)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: HttpException) {
                val vencida = exception.code() == 401 && actual.session != null
                AccountState(
                    session = actual.session.takeUnless { vencida },
                    error = when (exception.code()) {
                        400 -> "Revisa los datos ingresados."
                        401 -> if (vencida) "Tu sesión venció. Vuelve a entrar." else "Correo o contraseña incorrectos."
                        403 -> "La contraseña actual es incorrecta."
                        409 -> "Ya existe una cuenta con ese correo."
                        else -> "No se pudo completar la solicitud."
                    }
                )
            } catch (exception: ApiSinConfigurar) {
                actual.copy(busy = false, mensaje = null, error = "Falta configurar la dirección de la API de Usuarios.")
            } catch (exception: IOException) {
                actual.copy(busy = false, mensaje = null, error = "No se pudo conectar con Usuarios. Revisa la conexión.")
            } catch (exception: RuntimeException) {
                actual.copy(busy = false, mensaje = null, error = "Usuarios devolvió una respuesta inesperada.")
            }
        }
    }
}
