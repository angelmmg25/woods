package com.example.woods.ui.screens.detail

import com.example.woods.data.model.ObservationLocation

data class ObservationFormState(
    val title: String = "",
    val notes: String = "",
    val attempted: Boolean = false,
    val reviewed: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: String? = null,
    val savedMessage: String? = null,
    val photoPath: String? = null,
    val isCapturing: Boolean = false,
    val photoError: String? = null,
    val photoMessage: String? = null,
    val cameraPermissionBlocked: Boolean = false,
    val location: ObservationLocation? = null,
    val isLocating: Boolean = false,
    val locationError: String? = null,
    val locationMessage: String? = null,
    val locationPermissionBlocked: Boolean = false
) {
    val errors: ObservationErrors get() = ObservationValidator.validate(title, notes)
}

data class ObservationErrors(val title: String? = null, val notes: String? = null) {
    val isValid: Boolean get() = title == null && notes == null
}

object ObservationValidator {
    fun validate(title: String, notes: String): ObservationErrors = ObservationErrors(
        title = when {
            title.trim().isEmpty() -> "Escribe un título."
            title.trim().length < 3 -> "Usa al menos 3 caracteres."
            title.length > 80 -> "El título admite hasta 80 caracteres."
            else -> null
        },
        notes = when {
            notes.trim().isEmpty() -> "Describe tu observación."
            notes.trim().length < 10 -> "Usa al menos 10 caracteres."
            notes.length > 1000 -> "La descripción admite hasta 1000 caracteres."
            else -> null
        }
    )
}

