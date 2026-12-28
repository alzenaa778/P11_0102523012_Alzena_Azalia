package com.alzena.p11.data.device

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

sealed interface LocationResult {
    data class Success(val latitude: Double, val longitude: Double) : LocationResult
    data object PermissionDenied : LocationResult
    data object Unavailable : LocationResult
    data class Error(val message: String) : LocationResult
}

interface LocationRepository {
    suspend fun getCurrentLocation(): LocationResult
}

class FusedLocationRepository(context: Context) : LocationRepository {
    private val appContext = context.applicationContext
    private val client = LocationServices.getFusedLocationProviderClient(appContext)

    override suspend fun getCurrentLocation(): LocationResult {
        val permission = ContextCompat.checkSelfPermission(
            appContext, Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (permission != PackageManager.PERMISSION_GRANTED) {
            return LocationResult.PermissionDenied
        }

        return suspendCancellableCoroutine { continuation ->
            val cancellation = CancellationTokenSource()
            try {
                client.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellation.token
                ).addOnSuccessListener { location ->
                    val result = if (location == null) {
                        LocationResult.Unavailable
                    } else {
                        LocationResult.Success(location.latitude, location.longitude)
                    }
                    continuation.resume(result)
                }.addOnFailureListener {
                    continuation.resume(LocationResult.Error("Gagal membaca lokasi."))
                }.addOnCanceledListener {
                    continuation.resume(LocationResult.Unavailable)
                }
            } catch (e: SecurityException) {
                continuation.resume(LocationResult.PermissionDenied)
            }
            continuation.invokeOnCancellation { cancellation.cancel() }
        }
    }
}
