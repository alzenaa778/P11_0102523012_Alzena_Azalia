package com.alzena.p11.ui.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alzena.p11.data.device.LocationRepository
import com.alzena.p11.data.device.LocationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

sealed interface LocationUiState {
    data object Idle : LocationUiState
    data object Loading : LocationUiState
    data class Success(val latitude: Double, val longitude: Double) : LocationUiState
    data object PermissionDenied : LocationUiState
    data object Unavailable : LocationUiState
    data class Error(val message: String) : LocationUiState
}

class LocationViewModel(private val repository: LocationRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<LocationUiState>(LocationUiState.Idle)
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    fun fetchLocation() {
        if (_uiState.value == LocationUiState.Loading) return
        _uiState.value = LocationUiState.Loading
        viewModelScope.launch {
            val result = withTimeoutOrNull(15_000) { repository.getCurrentLocation() }
                ?: LocationResult.Unavailable
            _uiState.value = when (result) {
                is LocationResult.Success ->
                    LocationUiState.Success(result.latitude, result.longitude)
                LocationResult.PermissionDenied -> LocationUiState.PermissionDenied
                LocationResult.Unavailable -> LocationUiState.Unavailable
                is LocationResult.Error -> LocationUiState.Error(result.message)
            }
        }
    }

    fun onPermissionDenied() {
        _uiState.value = LocationUiState.PermissionDenied
    }

    /** Dipanggil saat layar dibuka lagi, mis. setelah dari Pengaturan. */
    fun onScreenResumed(permissionGranted: Boolean) {
        val state = _uiState.value
        val revoked = !permissionGranted && state is LocationUiState.Success
        val restored = permissionGranted && state == LocationUiState.PermissionDenied
        if (revoked || restored) _uiState.value = LocationUiState.Idle
    }
}
