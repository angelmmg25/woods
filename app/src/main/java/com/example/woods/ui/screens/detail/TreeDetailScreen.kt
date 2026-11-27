package com.example.woods.ui.screens.detail

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import com.example.woods.ui.components.*
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun SolutionDetailScreen(state: SolutionDetailUiState, onOpen: (String) -> Unit,
                         formState: ObservationFormState,
                         onTitle: (String) -> Unit,
                         onNotes: (String) -> Unit,
                         onReview: () -> Unit,
                         onSave: () -> Unit,
                         observationsState: ObservationListState,
                         onRetryObservations: () -> Unit,
                         onDeleteObservation: (com.example.woods.data.model.Observation) -> Unit,
                         onCancelDelete: () -> Unit,
                         onConfirmDelete: () -> Unit,
                         onPreparePhoto: () -> Uri?,
                         onPhotoResult: (Boolean) -> Unit,
                         onPhotoLaunchFailed: () -> Unit,
                         onRemovePhoto: () -> Unit,
                         onCameraPermissionDenied: (Boolean) -> Unit,
                         onAttachLocation: () -> Unit,
                         onLocationPermissionDenied: (Boolean) -> Unit,
                         onRemoveLocation: () -> Unit,
                         onCancelLocation: () -> Unit
) {
    val nativeActions = rememberObservationNativeActions(onPreparePhoto, onPhotoResult,
        onPhotoLaunchFailed, onCameraPermissionDenied, onAttachLocation, onLocationPermissionDenied)
    val lifecycleOwner = LocalLifecycleOwner.current
    val cancelLocation by rememberUpdatedState(onCancelLocation)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) cancelLocation()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val solution = state.solution
    var showObservationForm by rememberSaveable(state.solution?.id) { mutableStateOf(false) }
    var selectedSection by rememberSaveable(solution?.id) { mutableStateOf<String?>(null) }
    if (solution == null) {
        Text("Esta solución no está disponible. Vuelve al catálogo.", modifier = Modifier.padding(24.dp))
        return
    }
    val guideTitle = "Tutorial ilustrado"
    val sectionGroups = listOf(
        "Sobre la solución" to listOf(
            "Proyecto y sistema" to listOf(
                "Sistema: ${solution.system}",
                "Material: ${solution.material}",
                "Aplicación: ${solution.application}",
                "Qué resuelve: ${solution.need}"
            ),
            "Por qué elegir esta alternativa" to emptyList(),
            "Maderas y origen" to emptyList()
        ),
        "Preparación e instalación" to buildList {
            add("Condiciones de fabricación e instalación" to solution.conditions)
            add("Herramientas y materiales" to emptyList())
            add("Preparación y limitaciones" to (
                    listOf("Preparación") + solution.preparation +
                            listOf("Alcance y limitaciones") + solution.considerations
                    ))
            if (solution.accessorySteps.isNotEmpty()) {
                add(solution.accessoryTitle to emptyList())
            }
        },
        "Mantenimiento y referencias" to listOf(
            "Cuidados y mantenimiento" to solution.care,
            "Fuentes técnicas" to emptyList()
        )
    )
    val openSection: (String) -> Unit = { title ->
        focusManager.clearFocus()
        keyboard?.hide()
        selectedSection = title
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WoodsPhoto(
                    WoodsImages.projectKey(solution.projectId),
                    "Referencia visual de ${solution.application}",
                    Modifier.fillMaxWidth().height(210.dp).clip(MaterialTheme.shapes.medium)
                )
                Text(solution.category, color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.labelLarge)
                Text(solution.application, style = MaterialTheme.typography.headlineMedium)
                Text(solution.name, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary)
                Text(solution.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Button(onClick = { openSection(guideTitle) }, modifier = Modifier.fillMaxWidth()) {
                Text("Ver tutorial ilustrado", modifier = Modifier.padding(vertical = 4.dp))
            }
        }
        sectionGroups.forEach { (heading, sections) ->
            item {
                Text(heading, style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp))
            }
            items(sections, key = { it.first }) { (title, _) ->
                WoodsSectionRow(title, WoodsImages.sectionIcon(title)) { openSection(title) }
            }
        }
        item {
            if (!showObservationForm) {
                Button(onClick = { showObservationForm = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Realizar observación", modifier = Modifier.padding(vertical = 4.dp))
                }
            }
            AnimatedVisibility(visible = showObservationForm) {
                Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.large) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ObservationForm(formState, onTitle, onNotes, onReview, onSave, nativeActions.takePhoto,
                            onRemovePhoto, nativeActions.attachLocation, onRemoveLocation, onCancelLocation,
                            nativeActions.openAppSettings)
                        TextButton(onClick = { showObservationForm = false },
                            enabled = !formState.isSaving && !formState.isCapturing && !formState.isLocating) {
                            Text("Ocultar formulario")
                        }
                    }
                }
            }
        }
        item { ObservationListHeader(observationsState, onRetryObservations) }
        items(observationsState.items, key = { "observation-${it.id}" }) { observation ->
            ObservationCard(observation, canDelete = observationsState.deletingId == null,
                modifier = Modifier.animateItem(fadeInSpec = tween(160), placementSpec = tween(220),
                    fadeOutSpec = tween(140)),
                onDelete = { onDeleteObservation(observation) })
        }
        item { Text("Otras alternativas para este proyecto", style = MaterialTheme.typography.titleLarge) }
        items(state.related, key = { it.id }) { related ->
            Card(onClick = { onOpen(related.id) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    WoodsMaterialPhoto(related.species, Modifier.size(88.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(related.species, style = MaterialTheme.typography.titleMedium)
                        Text("Ver alternativa  ›", color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        item { Text("Síntesis educativa basada en fuentes técnicas. Verifica el manual del producto y las exigencias locales. Las dimensiones, uniones y cargas dependen del diseño; las techumbres requieren cálculo estructural.", style = MaterialTheme.typography.bodySmall) }
    }
    ObservationDeleteDialog(observationsState, onCancelDelete, onConfirmDelete)
    selectedSection?.let { title ->
        val lines = sectionGroups.firstNotNullOfOrNull { (_, sections) ->
            sections.firstOrNull { it.first == title }?.second
        }.orEmpty()
        SolutionInfoDialog(solution, title, lines) { selectedSection = null }
    }
}
