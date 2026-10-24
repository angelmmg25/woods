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
    var selectedSection by rememberSaveable(solution?.id) { mutableStateOf<Int?>(null) }
    if (solution == null) {
        Text("Esta solución no está disponible. Vuelve al catálogo.", modifier = Modifier.padding(24.dp))
        return
    }
    // The catalog remains the single source of technical content.
    val sections = buildList<Pair<String, List<String>>> {
        add("Proyecto y sistema" to listOf("Sistema: ${solution.system}", "Material: ${solution.material}", "Aplicación: ${solution.application}", "Qué resuelve: ${solution.need}"))
        add("Por qué elegir esta alternativa" to listOf(solution.material, solution.woodReason))
        add("Condiciones de fabricación e instalación" to solution.conditions)
        add("Herramientas y materiales" to (listOf("Herramientas y equipo") + solution.tools + listOf("Materiales y componentes") + solution.components))
        add("Preparación y limitaciones" to (listOf("Preparación") + solution.preparation + listOf("Alcance y limitaciones") + solution.considerations))
        add("Guía paso a paso" to (listOf("Recorrido orientativo. Para ejecutar, sigue el proyecto y las instrucciones de los productos seleccionados.") + solution.tutorial.mapIndexed { index, step -> "${index + 1}. ${step.title}\n${step.description}" }))
        if (solution.accessorySteps.isNotEmpty()) {
            add(solution.accessoryTitle to (listOf("Materiales complementarios") + solution.accessoryMaterials + solution.accessorySteps.mapIndexed { index, step -> "${index + 1}. ${step.title}\n${step.description}" }))
        }
        add("Cuidados y mantenimiento" to solution.care)
        add("Maderas y origen" to listOf(solution.species, solution.origin))
        add("Fuentes técnicas" to emptyList())
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            WoodsPhoto(WoodsImages.projectKey(solution.projectId), solution.application,
                Modifier.fillMaxWidth().height(210.dp).clip(MaterialTheme.shapes.medium))
            Spacer(Modifier.height(8.dp))
            Text("Referencia visual del proyecto", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            Text(solution.category, color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.labelLarge)
            Text(solution.name, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(10.dp))
            Text(solution.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    WoodsMaterialPhoto(solution.species, Modifier.fillMaxWidth().height(104.dp))
                    Text(WoodsImages.materialLabel(solution.species), style = MaterialTheme.typography.bodySmall)
                }
                if (!WoodsImages.materialKeys(solution.species).first().startsWith("origin_")) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        WoodsPhoto(WoodsImages.originKey(solution.species), "Origen de ${solution.species}",
                            Modifier.fillMaxWidth().height(104.dp).clip(MaterialTheme.shapes.small))
                        Text("Origen", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Consulta cada sección sin salir de la ficha.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(sections.size) { index ->
            WoodsSectionRow(sections[index].first, WoodsImages.sectionIcon(sections[index].first)) {
                focusManager.clearFocus()
                keyboard?.hide()
                selectedSection = index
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
    selectedSection?.let { index ->
        sections.getOrNull(index)?.let { section ->
            SolutionInfoDialog(solution, section.first, section.second) { selectedSection = null }
        }
    }
}
