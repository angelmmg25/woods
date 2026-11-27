package com.example.woods.ui.screens.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.example.woods.data.remote.Lugar
import com.example.woods.data.repository.PronosticoRepository
import com.google.gson.JsonParseException
import java.io.IOException
import java.text.Collator
import java.util.Locale
import retrofit2.HttpException

private val idioma = Locale.forLanguageTag("es")
private val paises by lazy {
    val orden = Collator.getInstance(idioma)
    Locale.getISOCountries()
        .associateWith { Locale.Builder().setRegion(it).build().getDisplayCountry(idioma) }
        .toList().sortedWith { a, b -> orden.compare(a.second, b.second) }
}

@Composable
internal fun AccountPlaceFields(
    lugar: Lugar?,
    habilitado: Boolean,
    repository: PronosticoRepository,
    solicitarBusqueda: Boolean = false,
    onBusquedaAtendida: () -> Unit = {},
    onLugar: (Lugar?) -> Unit
) {
    var codigo by rememberSaveable { mutableStateOf(lugar?.codigoPais.orEmpty()) }
    var ciudad by rememberSaveable { mutableStateOf(lugar?.ciudad.orEmpty()) }
    var elegirPais by rememberSaveable { mutableStateOf(false) }
    var consulta by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    var ciudades by remember { mutableStateOf<List<Lugar>?>(null) }
    var error by remember { mutableStateOf(false) }
    var ciudadInvalida by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val focoCiudad = remember { FocusRequester() }
    val pais = paises.firstOrNull { it.first == codigo }?.second.orEmpty()

    fun reiniciarBusqueda() {
        onLugar(null)
        consulta = null
        ciudades = null
        cargando = false
        error = false
        ciudadInvalida = false
    }

    fun buscarCiudad() {
        if (cargando || ciudades?.isNotEmpty() == true) return
        focusManager.clearFocus()
        ciudades = null
        error = false
        cargando = true
        consulta = ciudad.trim()
    }

    LaunchedEffect(solicitarBusqueda) {
        if (solicitarBusqueda) {
            onBusquedaAtendida()
            when {
                pais.isEmpty() -> elegirPais = true
                ciudad.trim().length !in 2..120 -> {
                    ciudadInvalida = true
                    focoCiudad.requestFocus()
                }
                else -> buscarCiudad()
            }
        }
    }

    LaunchedEffect(consulta, codigo) {
        val busqueda = consulta ?: return@LaunchedEffect
        try {
            ciudades = repository.buscarCiudades(busqueda, codigo, pais)
        } catch (_: IOException) {
            error = true
        } catch (_: HttpException) {
            error = true
        } catch (_: JsonParseException) {
            error = true
        }
        cargando = false
        consulta = null
    }

    OutlinedButton(
        onClick = { elegirPais = true },
        modifier = Modifier.fillMaxWidth(),
        enabled = habilitado
    ) { Text(if (pais.isEmpty()) "Elegir país" else "País: $pais") }
    if (elegirPais) CountryDialog(
        onCerrar = { elegirPais = false },
        onElegir = {
            if (codigo != it) {
                codigo = it
                ciudad = ""
                reiniciarBusqueda()
            }
            elegirPais = false
        }
    )

    OutlinedTextField(ciudad, {
        ciudad = it
        reiniciarBusqueda()
    }, label = { Text("Ciudad") }, modifier = Modifier.fillMaxWidth().focusRequester(focoCiudad), singleLine = true,
        isError = ciudadInvalida,
        supportingText = if (ciudadInvalida) {
            { Text("Escribe entre 2 y 120 caracteres para buscar.") }
        } else null,
        enabled = habilitado && pais.isNotEmpty())
    OutlinedButton(
        onClick = { buscarCiudad() },
        enabled = habilitado && !cargando && pais.isNotEmpty() && ciudad.trim().length in 2..120
    ) { Text("Buscar ciudad") }

    if (lugar == null) {
        Text("Busca tu ciudad y elige un resultado para confirmarla.", style = MaterialTheme.typography.bodySmall)
    } else {
        Text("Ciudad seleccionada: ${lugar.etiqueta}")
    }
    if (cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (error) Text("No pudimos buscar ciudades. Intenta de nuevo.", color = MaterialTheme.colorScheme.error)
    ciudades?.let { resultados ->
        if (resultados.isEmpty()) {
            Text("No encontramos ciudades. Revisa el nombre y el país.")
        } else {
            AlertDialog(
                onDismissRequest = { ciudades = null },
                title = { Text("Selecciona tu ciudad") },
                text = {
                    val repetidas = resultados.groupingBy(Lugar::etiqueta).eachCount()
                    LazyColumn(Modifier.heightIn(max = 320.dp)) {
                        items(resultados, key = Lugar::id) { resultado ->
                            TextButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    ciudad = resultado.ciudad
                                    ciudades = null
                                    onLugar(resultado)
                                }
                            ) {
                                val etiqueta = if (repetidas.getValue(resultado.etiqueta) > 1)
                                    "${resultado.etiqueta} (%.4f, %.4f)".format(idioma, resultado.latitud, resultado.longitud)
                                else resultado.etiqueta
                                Text(etiqueta)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { ciudades = null }) { Text("Cerrar") } }
            )
        }
    }
}

@Composable
private fun CountryDialog(onCerrar: () -> Unit, onElegir: (String) -> Unit) {
    var filtro by rememberSaveable { mutableStateOf("") }
    val clave = sinAcentos(filtro.trim())
    val opciones = remember(clave) { paises.filter { sinAcentos(it.second).contains(clave) } }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Elige tu país") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(filtro, { filtro = it }, label = { Text("Buscar país") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true)
                if (opciones.isEmpty()) Text("No encontramos ese país.")
                LazyColumn(Modifier.heightIn(max = 280.dp)) {
                    items(opciones, key = { it.first }) { (codigo, pais) ->
                        TextButton(onClick = { onElegir(codigo) }, modifier = Modifier.fillMaxWidth()) {
                            Text(pais)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}

private fun sinAcentos(texto: String): String =
    java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase(idioma)
