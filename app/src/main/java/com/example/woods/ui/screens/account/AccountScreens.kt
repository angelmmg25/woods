package com.example.woods.ui.screens.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.woods.data.remote.Lugar
import com.example.woods.data.repository.PronosticoRepository

@Composable
fun AccountGate(state: AccountState, vm: AccountViewModel, lugares: PronosticoRepository) {
    var registro by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var lugar by rememberSaveable { mutableStateOf<Lugar?>(null) }
    var foto by remember { mutableStateOf<String?>(null) }
    var preparandoFoto by remember { mutableStateOf(false) }
    var buscarCiudad by remember { mutableStateOf(false) }
    var errorRegistro by remember { mutableStateOf<String?>(null) }

    AccountForm(pantallaCompleta = true) {
        Text("Woods", style = MaterialTheme.typography.headlineLarge)
        Text(if (registro) "Crea tu cuenta" else "Inicia sesión", style = MaterialTheme.typography.titleLarge)
        if (registro) NombreField(nombre, { nombre = it }, !state.busy)
        OutlinedTextField(correo, { correo = it }, label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !state.busy,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        PasswordField(contrasena, { contrasena = it },
            if (registro) "Contraseña (mínimo 8 caracteres)" else "Contraseña", !state.busy)

        if (registro) {
            AccountPlaceFields(lugar, !state.busy, lugares, buscarCiudad, { buscarCiudad = false }) {
                lugar = it
                if (it != null) errorRegistro = null
            }
            AccountPhoto(foto, !state.busy, { foto = it }, { preparandoFoto = it })
        }
        AccountStatus(state)
        if (registro) errorRegistro?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        val ciudadElegida = lugar
        Button(
            onClick = {
                if (!registro) {
                    vm.iniciarSesion(correo, contrasena)
                } else {
                    vm.limpiarError()
                    errorRegistro = when {
                        !nombreValido(nombre) -> "Escribe un nombre de hasta 80 caracteres."
                        correo.isBlank() -> "Escribe tu correo electrónico."
                        correo.trim().length > 254 -> "El correo puede tener hasta 254 caracteres."
                        contrasena.isBlank() || contrasena.length !in 8..128 ->
                            "Escribe una contraseña de 8 a 128 caracteres."
                        else -> null
                    }
                    if (errorRegistro == null) {
                        if (ciudadElegida == null) {
                            errorRegistro = "Elige tu país y confirma una ciudad de la lista para continuar."
                            buscarCiudad = true
                        } else {
                            vm.registrar(nombre, correo, contrasena, ciudadElegida, foto)
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.busy && !preparandoFoto && (registro ||
                    (correo.isNotBlank() && correo.trim().length <= 254 &&
                            contrasena.isNotBlank() && contrasena.length <= 128))
        ) { Text(if (registro) "Crear cuenta" else "Entrar") }
        TextButton(
            onClick = {
                registro = !registro
                contrasena = ""
                lugar = null
                foto = null
                buscarCiudad = false
                errorRegistro = null
                vm.limpiarError()
            },
            enabled = !state.busy && !preparandoFoto
        ) { Text(if (registro) "Ya tengo una cuenta" else "Crear una cuenta") }
    }
}

@Composable
fun AccountProfile(state: AccountState, vm: AccountViewModel, lugares: PronosticoRepository) {
    val perfil = state.session?.perfil ?: return
    val completar = perfil.lugar == null
    AccountForm(pantallaCompleta = completar) {
        Text(if (completar) "Completa tu perfil" else "Mi perfil", style = MaterialTheme.typography.headlineSmall)
        Text(perfil.correo)
        if (completar) Text("Elige tu país y ciudad para continuar y consultar el pronóstico de tu zona.")
        key(perfil) {
            var nombre by rememberSaveable { mutableStateOf(perfil.nombre) }
            var lugar by rememberSaveable { mutableStateOf(perfil.lugar) }
            var fotoNueva by remember { mutableStateOf<String?>(null) }
            var preparandoFoto by remember { mutableStateOf(false) }

            if (!completar) NombreField(nombre, { nombre = it }, !state.busy)
            AccountPlaceFields(lugar, !state.busy, lugares) { lugar = it }
            AccountPhoto(fotoNueva ?: perfil.foto, !state.busy, { fotoNueva = it }, { preparandoFoto = it })

            val ciudadElegida = lugar
            val hayCambios = nombre.trim() != perfil.nombre || ciudadElegida != perfil.lugar || fotoNueva != null
            Button(
                onClick = { ciudadElegida?.let { vm.actualizarPerfil(nombre, it, fotoNueva) } },
                enabled = !state.busy && !preparandoFoto && nombreValido(nombre) && ciudadElegida != null && hayCambios,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (completar) "Guardar y continuar" else "Guardar perfil") }
        }
        if (!completar) {
            HorizontalDivider()
            PasswordChange(state, vm)
        }
        AccountStatus(state)
        TextButton(onClick = vm::cerrarSesion, enabled = !state.busy) { Text("Cerrar sesión") }
    }
}

@Composable
private fun PasswordChange(state: AccountState, vm: AccountViewModel) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }

    fun cerrar() {
        abierto = false
        actual = ""
        nueva = ""
        confirmacion = ""
    }

    LaunchedEffect(state.mensaje) {
        if (state.mensaje == "Contraseña actualizada.") cerrar()
    }
    if (!abierto) {
        TextButton(onClick = { vm.limpiarError(); abierto = true }, enabled = !state.busy) {
            Text("Cambiar contraseña")
        }
        return
    }

    Text("Cambiar contraseña", style = MaterialTheme.typography.titleMedium)
    PasswordField(actual, { actual = it }, "Contraseña actual", !state.busy)
    PasswordField(nueva, { nueva = it }, "Nueva contraseña (mínimo 8 caracteres)", !state.busy)
    PasswordField(confirmacion, { confirmacion = it }, "Confirma la nueva contraseña", !state.busy)
    if (confirmacion.isNotEmpty() && confirmacion != nueva) {
        Text("Las contraseñas nuevas no coinciden.", color = MaterialTheme.colorScheme.error)
    } else if (nueva.isNotEmpty() && nueva == actual) {
        Text("Elige una contraseña distinta de la actual.", color = MaterialTheme.colorScheme.error)
    }
    Button(
        onClick = { vm.cambiarContrasena(actual, nueva, confirmacion) },
        enabled = !state.busy && actual.isNotBlank() && actual.length <= 128 &&
                nueva.isNotBlank() && nueva.length in 8..128 && confirmacion == nueva && nueva != actual,
        modifier = Modifier.fillMaxWidth()
    ) { Text("Guardar nueva contraseña") }
    TextButton(onClick = { cerrar(); vm.limpiarError() }, enabled = !state.busy) { Text("Cancelar") }
}

private fun nombreValido(nombre: String) = nombre.isNotBlank() && nombre.trim().length <= 80

@Composable
private fun NombreField(nombre: String, onChange: (String) -> Unit, habilitado: Boolean) {
    OutlinedTextField(nombre, onChange, label = { Text("Nombre") },
        modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = habilitado)
}

@Composable
private fun PasswordField(valor: String, onChange: (String) -> Unit, etiqueta: String, habilitado: Boolean) {
    OutlinedTextField(valor, onChange, label = { Text(etiqueta) }, modifier = Modifier.fillMaxWidth(),
        singleLine = true, enabled = habilitado, visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
}

@Composable
private fun AccountForm(pantallaCompleta: Boolean = false, contenido: @Composable ColumnScope.() -> Unit) {
    Surface {
        val insets = if (pantallaCompleta) Modifier.safeDrawingPadding() else Modifier
        Box(Modifier.fillMaxSize().then(insets).imePadding().verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 460.dp).fillMaxWidth().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = contenido
            )
        }
    }
}

@Composable
private fun AccountStatus(state: AccountState) {
    if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    state.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
}
