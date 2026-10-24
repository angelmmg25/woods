package com.example.woods.data.local

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.woods.data.model.ObservationLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class ObservationLocationUnavailable(message: String) : Exception(message)

class ObservationLocationClient(context: Context) {
    private val appContext = context.applicationContext

    // Permissions are checked immediately before accessing the native location service.
    @SuppressLint("MissingPermission")
    suspend fun currentLocation(): ObservationLocation = withContext(Dispatchers.Main.immediate) {
        withTimeout(20_000L) {
            val fine = ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (!fine && !coarse) throw SecurityException("Location permission is not granted")
            val manager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: throw ObservationLocationUnavailable("Este dispositivo no dispone de servicio de ubicación.")
            if (!LocationManagerCompat.isLocationEnabled(manager)) {
                throw ObservationLocationUnavailable("Activa la ubicación del teléfono y vuelve a intentarlo.")
            }
            val enabled = manager.getProviders(true)
            val providers = listOf("fused", LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
                .filter { it in enabled && (fine || it != LocationManager.GPS_PROVIDER) }
            if (providers.isEmpty()) {
                throw ObservationLocationUnavailable("No hay un proveedor disponible para el permiso concedido. Activa la ubicación y comprueba los servicios de ubicación del teléfono.")
            }
            suspendCancellableCoroutine<ObservationLocation> { continuation ->
                val signals = providers.map { CancellationSignal() }
                fun stopRequests() { signals.forEach { it.cancel() } }
                continuation.invokeOnCancellation { stopRequests() }
                var remaining = providers.size
                fun unavailable() {
                    remaining -= 1
                    if (remaining == 0 && continuation.isActive) {
                        continuation.resumeWithException(ObservationLocationUnavailable(
                            "No se pudo obtener la ubicación. Prueba en un lugar con mejor señal o guarda sin ubicación."))
                        stopRequests()
                    }
                }
                providers.forEachIndexed { index, provider ->
                    if (!continuation.isActive) return@forEachIndexed
                    try {
                        LocationManagerCompat.getCurrentLocation(manager, provider, signals[index],
                            ContextCompat.getMainExecutor(appContext)) { location ->
                            if (continuation.isActive) {
                                val result = location?.let {
                                    ObservationLocation.fromOrNull(it.latitude, it.longitude,
                                        if (it.hasAccuracy()) it.accuracy else null)
                                }
                                if (result != null) {
                                    continuation.resume(result)
                                    stopRequests()
                                } else unavailable()
                            }
                        }
                    } catch (error: SecurityException) {
                        if (continuation.isActive) continuation.resumeWithException(error)
                        stopRequests()
                    } catch (_: IllegalArgumentException) {
                        unavailable()
                    }
                }
            }
        }
    }
}
