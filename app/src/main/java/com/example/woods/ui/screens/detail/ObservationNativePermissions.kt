package com.example.woods.ui.screens.detail

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

data class ObservationNativeActions(
    val takePhoto: () -> Unit,
    val attachLocation: () -> Unit,
    val openAppSettings: () -> Unit
)

@Composable
fun rememberObservationNativeActions(
    onPreparePhoto: () -> Uri?,
    onPhotoResult: (Boolean) -> Unit,
    onPhotoLaunchFailed: () -> Unit,
    onCameraPermissionDenied: (Boolean) -> Unit,
    onAttachLocation: () -> Unit,
    onLocationPermissionDenied: (Boolean) -> Unit
): ObservationNativeActions {
    val context = LocalContext.current
    val activity = context.findActivity()
    var rationale by rememberSaveable { mutableStateOf<String?>(null) }
    var settingsError by rememberSaveable { mutableStateOf(false) }
    var permissionInFlight by rememberSaveable { mutableStateOf(false) }
    fun granted(permission: String) = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    fun shouldExplain(permission: String) = activity?.let {
        ActivityCompat.shouldShowRequestPermissionRationale(it, permission)
    } ?: false

    val camera = rememberLauncherForActivityResult(ObservationCameraContract(), onPhotoResult)
    val launchCamera: () -> Unit = {
        if (!granted(Manifest.permission.CAMERA)) {
            onCameraPermissionDenied(false)
        } else {
            val uri = onPreparePhoto()
            if (uri != null) {
                try { camera.launch(uri) }
                catch (_: ActivityNotFoundException) { onPhotoLaunchFailed() }
                catch (_: SecurityException) { onPhotoLaunchFailed() }
                catch (_: IllegalArgumentException) { onPhotoLaunchFailed() }
            }
        }
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        permissionInFlight = false
        if (allowed) launchCamera()
        else onCameraPermissionDenied(!shouldExplain(Manifest.permission.CAMERA))
    }
    val locationPermissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { _ ->
        permissionInFlight = false
        if (granted(Manifest.permission.ACCESS_COARSE_LOCATION) || granted(Manifest.permission.ACCESS_FINE_LOCATION)) {
            onAttachLocation()
        } else {
            onLocationPermissionDenied(!shouldExplain(Manifest.permission.ACCESS_COARSE_LOCATION) &&
                !shouldExplain(Manifest.permission.ACCESS_FINE_LOCATION))
        }
    }
    val requestCamera: () -> Unit = {
        if (!permissionInFlight) {
            permissionInFlight = true
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }
    val requestLocation: () -> Unit = {
        if (!permissionInFlight) {
            permissionInFlight = true
            locationPermissions.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION))
        }
    }
    if (rationale != null) {
        val cameraRationale = rationale == "camera"
        AlertDialog(onDismissRequest = { rationale = null },
            title = { Text(if (cameraRationale) "Permiso de cámara" else "Permiso de ubicación") },
            text = { Text(if (cameraRationale)
                "Permite el acceso a la cámara para tomar una foto y adjuntarla a tu observación. Puedes continuar sin foto."
                else "Permite la ubicación para adjuntar las coordenadas del lugar a tu observación. Puedes elegir ubicación aproximada o continuar sin ubicación.") },
            confirmButton = { TextButton(onClick = {
                rationale = null
                if (cameraRationale) requestCamera() else requestLocation()
            }) { Text("Continuar") } },
            dismissButton = { TextButton(onClick = { rationale = null }) { Text("Ahora no") } })
    }
    if (settingsError) {
        AlertDialog(onDismissRequest = { settingsError = false }, title = { Text("No se pudieron abrir los ajustes") },
            text = { Text("Puedes revisar los permisos desde Ajustes del teléfono > Aplicaciones > Woods > Permisos.") },
            confirmButton = { TextButton(onClick = { settingsError = false }) { Text("Aceptar") } })
    }
    return ObservationNativeActions(
        takePhoto = {
            if (!permissionInFlight) {
                if (granted(Manifest.permission.CAMERA)) launchCamera()
                else if (shouldExplain(Manifest.permission.CAMERA)) rationale = "camera"
                else requestCamera()
            }
        },
        attachLocation = {
            if (!permissionInFlight) {
                if (granted(Manifest.permission.ACCESS_COARSE_LOCATION) || granted(Manifest.permission.ACCESS_FINE_LOCATION)) onAttachLocation()
                else if (shouldExplain(Manifest.permission.ACCESS_COARSE_LOCATION) || shouldExplain(Manifest.permission.ACCESS_FINE_LOCATION)) rationale = "location"
                else requestLocation()
            }
        },
        openAppSettings = {
            try { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}"))) }
            catch (_: ActivityNotFoundException) { settingsError = true }
            catch (_: SecurityException) { settingsError = true }
        }
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
