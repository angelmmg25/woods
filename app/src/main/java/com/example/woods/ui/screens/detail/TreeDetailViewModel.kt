package com.example.woods.ui.screens.detail

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.woods.data.model.Observation
import com.example.woods.data.model.ObservationLocation
import com.example.woods.data.local.ObservationLocationClient
import com.example.woods.data.local.ObservationLocationUnavailable
import com.example.woods.data.local.ObservationPhotoStore
import com.example.woods.data.repository.ObservationRepository
import com.example.woods.data.repository.SolutionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SolutionDetailViewModel(
    repository: SolutionRepository,
    id: String,
    private val savedState: SavedStateHandle,
    private val observationRepository: ObservationRepository,
    private val photoStore: ObservationPhotoStore,
    private val locationClient: ObservationLocationClient
) : ViewModel() {
    private val solution = repository.findById(id)
    val uiState = SolutionDetailUiState(
        solution,
        solution?.relatedIds?.mapNotNull(repository::findById).orEmpty()
    )
    private val _formState = MutableStateFlow(ObservationFormState(
        title = savedState["observationTitle"] ?: "",
        notes = savedState["observationNotes"] ?: "",
        photoPath = savedState["observationPhotoPath"],
        isCapturing = savedState.get<String>("pendingObservationPhoto") != null,
        location = ObservationLocation.fromOrNull(savedState["observationLatitude"],
            savedState["observationLongitude"], savedState["observationAccuracy"])
    ))
    val formState = _formState.asStateFlow()
    private val _observationsState = MutableStateFlow(ObservationListState())
    val observationsState = _observationsState.asStateFlow()
    private var observationsJob: Job? = null
    private var locationJob: Job? = null

    init { loadObservations() }

    fun changeTitle(value: String) {
        if (_formState.value.isSaving || _formState.value.isCapturing || _formState.value.isLocating) return
        savedState["observationTitle"] = value
        _formState.update { it.copy(title = value, reviewed = false, saveError = null, savedMessage = null) }
    }

    fun changeNotes(value: String) {
        if (_formState.value.isSaving || _formState.value.isCapturing || _formState.value.isLocating) return
        savedState["observationNotes"] = value
        _formState.update { it.copy(notes = value, reviewed = false, saveError = null, savedMessage = null) }
    }

    fun reviewObservation() {
        if (_formState.value.isSaving || _formState.value.isCapturing || _formState.value.isLocating) return
        _formState.update { it.copy(attempted = true, reviewed = it.errors.isValid, saveError = null, savedMessage = null) }
    }

    fun preparePhotoCapture(): Uri? {
        val state = _formState.value
        if (state.isSaving || state.isCapturing || state.isLocating) return null
        return try {
            val target = photoStore.prepareCapture()
            // Save the path before opening the camera so Activity recreation can recover the result.
            savedState["pendingObservationPhoto"] = target.path
            _formState.update { it.copy(isCapturing = true, photoError = null, photoMessage = null, cameraPermissionBlocked = false) }
            target.uri
        } catch (_: Exception) {
            _formState.update { it.copy(photoError = "No se pudo preparar la foto. Comprueba el espacio del dispositivo e inténtalo otra vez.") }
            null
        }
    }

    fun onPhotoCaptured(success: Boolean) {
        finishPhotoCapture(success, null)
    }

    fun onPhotoLaunchFailed() {
        finishPhotoCapture(false, "No se pudo abrir la cámara. Comprueba que tengas una aplicación de cámara disponible.")
    }

    private fun finishPhotoCapture(success: Boolean, launchError: String?) {
        val pending = savedState.get<String>("pendingObservationPhoto") ?: return
        savedState.set<String?>("pendingObservationPhoto", null)
        photoStore.revokeCaptureAccess(pending)
        if (success && photoStore.isReady(pending)) {
            val previous = _formState.value.photoPath
            savedState["observationPhotoPath"] = pending
            _formState.update { it.copy(photoPath = pending, isCapturing = false, reviewed = false,
                photoError = null, photoMessage = "Foto adjuntada al borrador.", savedMessage = null, saveError = null) }
            if (previous != pending) photoStore.deletePhoto(previous)
        } else {
            photoStore.deletePhoto(pending)
            _formState.update { it.copy(isCapturing = false,
                photoError = launchError ?: if (success) "No se pudo leer la foto. Intenta tomarla otra vez." else null,
                photoMessage = if (!success && launchError == null) "Captura cancelada. Se conserva tu borrador." else null) }
        }
    }

    fun removeDraftPhoto() {
        val state = _formState.value
        if (state.isSaving || state.isCapturing || state.isLocating) return
        savedState.set<String?>("observationPhotoPath", null)
        _formState.update { it.copy(photoPath = null, reviewed = false, photoError = null,
            photoMessage = "Foto quitada del borrador.", saveError = null, savedMessage = null) }
        photoStore.deletePhoto(state.photoPath)
    }

    fun onCameraPermissionDenied(blocked: Boolean) {
        _formState.update { it.copy(cameraPermissionBlocked = blocked,
            photoError = if (blocked) "El permiso de cámara está bloqueado. Puedes habilitarlo en los ajustes de Woods o guardar sin foto."
            else "No se concedió el permiso de cámara. Puedes intentarlo de nuevo o guardar sin foto.") }
    }

    fun onLocationPermissionDenied(blocked: Boolean) {
        _formState.update { it.copy(locationPermissionBlocked = blocked,
            locationError = if (blocked) "El permiso de ubicación está bloqueado. Puedes habilitarlo en los ajustes de Woods o guardar sin ubicación."
            else "No se concedió el permiso de ubicación. Puedes intentarlo de nuevo o guardar sin ubicación.") }
    }

    fun attachCurrentLocation() {
        val state = _formState.value
        if (state.isSaving || state.isCapturing || state.isLocating) return
        _formState.update { it.copy(isLocating = true, locationError = null, locationMessage = null,
            locationPermissionBlocked = false) }
        locationJob = viewModelScope.launch {
            try {
                val location = locationClient.currentLocation()
                savedState["observationLatitude"] = location.latitude
                savedState["observationLongitude"] = location.longitude
                savedState["observationAccuracy"] = location.accuracyMeters
                _formState.update { it.copy(location = location, isLocating = false, reviewed = false,
                    locationMessage = "Ubicación adjuntada al borrador.", saveError = null, savedMessage = null) }
            } catch (_: TimeoutCancellationException) {
                _formState.update { it.copy(isLocating = false,
                    locationError = "La búsqueda tardó demasiado. Comprueba la señal y vuelve a intentarlo, o guarda sin ubicación.") }
            } catch (cancelled: CancellationException) {
                // Explicit cancel resets the state; an old cancelled job must not reset a newer request.
                throw cancelled
            } catch (_: SecurityException) {
                _formState.update { it.copy(isLocating = false,
                    locationError = "El permiso de ubicación no está disponible. Pulsa Adjuntar ubicación actual para solicitarlo otra vez.") }
            } catch (error: ObservationLocationUnavailable) {
                _formState.update { it.copy(isLocating = false, locationError = error.message) }
            } catch (_: Exception) {
                _formState.update { it.copy(isLocating = false,
                    locationError = "No se pudo obtener la ubicación. Inténtalo de nuevo o guarda sin ubicación.") }
            }
        }
    }

    fun cancelLocationSearch() {
        if (!_formState.value.isLocating) return
        locationJob?.cancel()
        locationJob = null
        _formState.update { it.copy(isLocating = false, locationMessage = "Búsqueda cancelada. Se conserva tu borrador.") }
    }

    fun removeDraftLocation() {
        val state = _formState.value
        if (state.isSaving || state.isCapturing || state.isLocating) return
        clearSavedLocation()
        _formState.update { it.copy(location = null, reviewed = false, locationError = null,
            locationMessage = "Ubicación quitada del borrador.", saveError = null, savedMessage = null) }
    }

    private fun clearSavedLocation() {
        savedState.set<Double?>("observationLatitude", null)
        savedState.set<Double?>("observationLongitude", null)
        savedState.set<Float?>("observationAccuracy", null)
    }

    override fun onCleared() {
        locationJob?.cancel()
        // Navigation away discards unsaved photo files. Never remove an in-flight save's attachment.
        if (!_formState.value.isSaving) photoStore.deletePhoto(_formState.value.photoPath)
        savedState.get<String>("pendingObservationPhoto")?.let {
            photoStore.revokeCaptureAccess(it)
            photoStore.deletePhoto(it)
        }
        super.onCleared()
    }

    fun saveObservation() {
        val current = _formState.value
        if (current.isSaving || current.isCapturing || current.isLocating) return
        if (!current.errors.isValid || !current.reviewed) {
            _formState.update { it.copy(attempted = true, reviewed = it.errors.isValid) }
            return
        }
        val solutionId = solution?.id ?: return
        if (current.photoPath != null && !photoStore.isReady(current.photoPath)) {
            _formState.update { it.copy(photoError = "La foto no está disponible. Vuelve a tomarla o quítala antes de guardar.") }
            return
        }
        // Set the flag before launching so repeated taps cannot insert twice.
        _formState.update { it.copy(isSaving = true, saveError = null, savedMessage = null) }
        viewModelScope.launch {
            try {
                observationRepository.save(solutionId, current.title, current.notes, current.photoPath, current.location)
                savedState["observationTitle"] = ""
                savedState["observationNotes"] = ""
                savedState.set<String?>("observationPhotoPath", null)
                clearSavedLocation()
                _formState.value = ObservationFormState(savedMessage = "Observación guardada en este dispositivo.")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep the draft if storage fails, so the user can retry.
                _formState.update { it.copy(isSaving = false, saveError = "No se pudo guardar la observación. Tu borrador sigue aquí; inténtalo otra vez.") }
            }
        }
    }

    fun loadObservations() {
        observationsJob?.cancel()
        val solutionId = solution?.id ?: return
        _observationsState.update { it.copy(isLoading = true, loadError = null) }
        observationsJob = viewModelScope.launch {
            try {
                observationRepository.observeForSolution(solutionId).collect { observations ->
                    _observationsState.update { it.copy(items = observations, isLoading = false, loadError = null) }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _observationsState.update { it.copy(isLoading = false, loadError = "No se pudieron cargar las observaciones. Inténtalo de nuevo.") }
            }
        }
    }

    fun requestDelete(observation: Observation) {
        val state = _observationsState.value
        if (state.deletingId != null || state.items.none { it.id == observation.id }) return
        _observationsState.update { it.copy(pendingDelete = observation, actionMessage = null, deleteError = null) }
    }

    fun cancelDelete() {
        if (_observationsState.value.deletingId != null) return
        _observationsState.update { it.copy(pendingDelete = null) }
    }

    fun confirmDelete() {
        val state = _observationsState.value
        val observation = state.pendingDelete ?: return
        val solutionId = solution?.id ?: return
        if (state.deletingId != null) return
        _observationsState.update { it.copy(deletingId = observation.id, deleteError = null, actionMessage = null) }
        viewModelScope.launch {
            try {
                val deleted = observationRepository.delete(solutionId, observation.id)
                _observationsState.update { it.copy(
                    pendingDelete = null, deletingId = null,
                    actionMessage = if (deleted) "Observación eliminada." else "Esta observación ya no estaba guardada."
                ) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _observationsState.update { it.copy(pendingDelete = null, deletingId = null,
                    deleteError = "No se pudo eliminar la observación. Inténtalo de nuevo.") }
            }
        }
    }
}
