package com.example.woods.ui.screens.account

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.woods.data.local.orientarFoto
import com.example.woods.ui.screens.detail.ObservationCameraContract
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun AccountPhoto(
    foto: String?,
    habilitado: Boolean,
    onFoto: (String) -> Unit,
    onProcesando: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val resolver = context.contentResolver
    val directorio = remember(context) { File(context.cacheDir, "account_photos") }
    val scope = rememberCoroutineScope()
    var procesando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var capturaPendiente by rememberSaveable { mutableStateOf<String?>(null) }
    val imagen by produceState<Bitmap?>(null, foto) {
        value = withContext(Dispatchers.IO) {
            foto?.let {
                try {
                    val bytes = Base64.decode(it, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } catch (_: IllegalArgumentException) { null }
            }
        }
    }
    fun uriDe(archivo: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.observation.files", archivo)

    fun procesar(uri: Uri, temporal: File? = null) {
        procesando = true
        onProcesando(true)
        error = null
        scope.launch {
            try {
                val nueva = withContext(Dispatchers.IO) { prepararFoto(resolver, uri) }
                if (nueva == null) error = "No pudimos abrir esta imagen. Elige otra foto."
                else onFoto(nueva)
            } finally {
                temporal?.delete()
                procesando = false
                onProcesando(false)
            }
        }
    }

    val selector = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { procesar(it) }
    }
    val contratoCamara = remember { ObservationCameraContract() }
    val camara = rememberLauncherForActivityResult(contratoCamara) { tomada ->
        val nombre = capturaPendiente
        capturaPendiente = null
        if (nombre != null) {
            val archivo = File(directorio, nombre)
            val uri = uriDe(archivo)
            context.revokeUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            if (tomada) procesar(uri, archivo) else archivo.delete()
        }
    }

    fun tomarFoto() {
        var archivo: File? = null
        val problema = try {
            if (!directorio.isDirectory && !directorio.mkdirs()) throw IOException()
            val destino = File.createTempFile("perfil_", ".jpg", directorio)
            archivo = destino
            capturaPendiente = destino.name
            camara.launch(uriDe(destino))
            null
        } catch (_: IOException) {
            "No pudimos preparar la foto. Intenta de nuevo."
        } catch (_: ActivityNotFoundException) {
            "No hay una cámara disponible. Puedes elegir una foto del teléfono."
        } catch (_: SecurityException) {
            "No pudimos abrir la cámara. Revisa el permiso de cámara de Woods."
        } catch (_: IllegalArgumentException) {
            "No pudimos preparar la foto. Intenta de nuevo."
        }
        if (problema != null) {
            archivo?.delete()
            capturaPendiente = null
            error = problema
        }
    }

    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) tomarFoto()
        else error = "Puedes seguir sin foto o habilitar la cámara en los permisos de Woods."
    }

    imagen?.let {
        Image(it.asImageBitmap(), "Foto de perfil", Modifier.size(104.dp).clip(CircleShape),
            contentScale = ContentScale.Crop)
    }
    Text("Foto de perfil (opcional)", style = MaterialTheme.typography.bodyMedium)
    val botonesHabilitados = habilitado && !procesando && capturaPendiente == null
    OutlinedButton(onClick = {
        error = null
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            tomarFoto()
        } else {
            permiso.launch(Manifest.permission.CAMERA)
        }
    }, enabled = botonesHabilitados) { Text("Tomar foto") }
    OutlinedButton(onClick = {
        try {
            error = null
            selector.launch("image/*")
        } catch (_: ActivityNotFoundException) {
            error = "No pudimos abrir el selector de fotos."
        }
    }, enabled = botonesHabilitados) { Text("Elegir foto desde el teléfono") }
    if (procesando) Text("Preparando foto…")
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

private fun prepararFoto(resolver: ContentResolver, uri: Uri): String? {
    try {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
        if (limites.outWidth <= 0 || limites.outHeight <= 0) return null

        var escala = 1
        while (maxOf(limites.outWidth, limites.outHeight) / escala > 512) escala *= 2
        val orientacion = try {
            resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: IOException) { ExifInterface.ORIENTATION_NORMAL }

        val opciones = BitmapFactory.Options().apply { inSampleSize = escala }
        val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
            ?: return null
        val orientado = orientarFoto(bitmap, orientacion)
        try {
            val salida = ByteArrayOutputStream()
            if (!orientado.compress(Bitmap.CompressFormat.JPEG, 82, salida) || salida.size() > 262_500) return null
            return Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
        } finally {
            orientado.recycle()
        }
    } catch (_: IOException) {
        return null
    } catch (_: SecurityException) {
        return null
    } catch (_: IllegalArgumentException) {
        return null
    }
}
