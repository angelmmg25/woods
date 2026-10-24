package com.example.woods.ui.screens.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.woods.data.local.ObservationPhotoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class PhotoPreview(val image: ImageBitmap? = null, val isLoading: Boolean = true)

@Composable
fun ObservationPhoto(path: String, description: String) {
    val context = LocalContext.current.applicationContext
    val store = remember(context) { ObservationPhotoStore(context) }
    val preview by produceState(PhotoPreview(), path, store) {
        value = PhotoPreview()
        val image = withContext(Dispatchers.IO) { store.loadPreview(path)?.asImageBitmap() }
        value = PhotoPreview(image = image, isLoading = false)
    }
    val image = preview.image
    when {
        preview.isLoading -> Text("Cargando foto…", style = MaterialTheme.typography.bodySmall)
        image != null -> Image(bitmap = image, contentDescription = description,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().height(220.dp).clip(MaterialTheme.shapes.medium))
        else -> Text("No se pudo cargar esta foto.", color = MaterialTheme.colorScheme.error)
    }
}
