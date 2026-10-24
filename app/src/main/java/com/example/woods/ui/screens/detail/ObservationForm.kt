package com.example.woods.ui.screens.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.woods.R

@Composable
fun ObservationForm(
    state: ObservationFormState,
    onTitle: (String) -> Unit,
    onNotes: (String) -> Unit,
    onReview: () -> Unit,
    onSave: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onAttachLocation: () -> Unit,
    onRemoveLocation: () -> Unit,
    onCancelLocation: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val titleFocus = remember { FocusRequester() }
    val notesFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val dismissKeyboard: () -> Unit = {
        focusManager.clearFocus()
        keyboard?.hide()
    }
    val reviewAndFocus: () -> Unit = {
        onReview()
        // Display rules stay in the UI; validation rules remain in ObservationValidator.
        when {
            state.errors.title != null -> titleFocus.requestFocus()
            state.errors.notes != null -> notesFocus.requestFocus()
            else -> dismissKeyboard()
        }
    }
    val titleError = state.errors.title.takeIf { state.attempted }
    val notesError = state.errors.notes.takeIf { state.attempted }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Realizar una observación", style = MaterialTheme.typography.titleLarge)
        Text("Anota una duda o una condición del lugar para esta solución.")
        Text("Revisa el borrador y guárdalo para consultarlo después en esta ficha.", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
            value = state.title, onValueChange = onTitle,
            label = { Text("Título *") }, singleLine = true, enabled = !state.isSaving && !state.isCapturing && !state.isLocating,
            isError = titleError != null,
            trailingIcon = { if (titleError != null) ObservationErrorIcon() },
            supportingText = { Text(titleError ?: "${state.title.length}/80 caracteres") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { notesFocus.requestFocus() }),
            modifier = Modifier.fillMaxWidth().focusRequester(titleFocus)
        )
        OutlinedTextField(
            value = state.notes, onValueChange = onNotes,
            label = { Text("Descripción *") }, minLines = 3, maxLines = 6, enabled = !state.isSaving && !state.isCapturing && !state.isLocating,
            isError = notesError != null,
            trailingIcon = { if (notesError != null) ObservationErrorIcon() },
            supportingText = { Text(notesError ?: "${state.notes.length}/1000 caracteres") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().focusRequester(notesFocus)
        )
        Text("Foto del lugar o material (opcional)", style = MaterialTheme.typography.titleSmall)
        state.photoPath?.let { path ->
            ObservationPhoto(path, "Foto adjunta a tu observación")
        }
        OutlinedButton(onClick = { dismissKeyboard(); onTakePhoto() }, enabled = !state.isSaving && !state.isCapturing && !state.isLocating,
            modifier = Modifier.fillMaxWidth()) {
            Text(if (state.isCapturing) "Esperando a la cámara…"
            else if (state.photoPath == null) "Tomar foto" else "Volver a tomar foto")
        }
        if (state.photoPath != null) {
            TextButton(onClick = onRemovePhoto, enabled = !state.isSaving && !state.isCapturing && !state.isLocating) { Text("Quitar foto") }
        }
        state.photoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.photoMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        Text("Ubicación del lugar (opcional)", style = MaterialTheme.typography.titleSmall)
        Text("Se obtiene solo al solicitarla y se guarda con esta observación.", style = MaterialTheme.typography.bodySmall)
        state.location?.let { ObservationLocationSummary(it) }
        OutlinedButton(onClick = { dismissKeyboard(); onAttachLocation() },
            enabled = !state.isSaving && !state.isCapturing && !state.isLocating,
            modifier = Modifier.fillMaxWidth()) {
            Text(if (state.isLocating) "Obteniendo ubicación…"
            else if (state.location == null) "Adjuntar ubicación actual" else "Actualizar ubicación")
        }
        AnimatedVisibility(visible = state.isLocating,
            enter = fadeIn(tween(160)) + expandVertically(tween(200)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(180))) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                TextButton(onClick = onCancelLocation, enabled = state.isLocating) {
                    Text("Cancelar búsqueda de ubicación")
                }
            }
        }
        if (state.location != null) {
            TextButton(onClick = onRemoveLocation,
                enabled = !state.isSaving && !state.isCapturing && !state.isLocating) { Text("Quitar ubicación") }
        }
        state.locationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.locationMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        if (state.cameraPermissionBlocked || state.locationPermissionBlocked) {
            TextButton(onClick = onOpenSettings,
                enabled = !state.isSaving && !state.isCapturing && !state.isLocating) { Text("Abrir ajustes de permisos") }
        }
        OutlinedButton(onClick = reviewAndFocus, enabled = !state.isSaving && !state.isCapturing && !state.isLocating, modifier = Modifier.fillMaxWidth()) { Text("Realizar observación") }
        // The outgoing content retains its snapshot while closing after a successful save.
        AnimatedContent(
            targetState = if (state.reviewed) state.title.trim() to state.notes.trim() else null,
            contentKey = { it != null },
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "Vista previa de observación"
        ) { preview ->
            if (preview != null) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Observación lista para guardar:", color = MaterialTheme.colorScheme.primary)
                    Text(preview.first, style = MaterialTheme.typography.titleMedium)
                    Text(preview.second)
                    Button(onClick = { dismissKeyboard(); onSave() },
                        enabled = state.reviewed && !state.isSaving && !state.isCapturing && !state.isLocating,
                        modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (state.isSaving) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            }
                            Text(if (state.isSaving) "Guardando…" else "Guardar observación")
                        }
                    }
                }
            }
        }
        val feedback = state.saveError?.let { it to true } ?: state.savedMessage?.let { it to false }
        AnimatedContent(targetState = feedback,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "Resultado del guardado") { result ->
            if (result != null) {
                Text(result.first,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = if (result.second) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun ObservationErrorIcon() {
    Icon(painterResource(R.drawable.ic_observation_error), contentDescription = "Error en el campo")
}
