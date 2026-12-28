package com.alzena.p11.ui.location

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alzena.p11.ui.home.Book
import java.util.Locale

private fun hasCoarsePermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

@Composable
fun LocationScreen(book: Book, viewModel: LocationViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.fetchLocation() else viewModel.onPermissionDenied()
    }

    LifecycleResumeEffect(Unit) {
        viewModel.onScreenResumed(hasCoarsePermission(context))
        onPauseOrDispose { }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("Kembali") }
        Text("Lokasi Saya", style = MaterialTheme.typography.headlineMedium)

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium)
                Text("Titik pengambilan: ${book.pickupPoint}")
            }
        }

        Text(
            "Lokasi perkiraan dipakai satu kali saat tombol ditekan. " +
                "Data tidak disimpan dan tidak dikirim ke server."
        )

        Button(
            enabled = state != LocationUiState.Loading,
            onClick = {
                if (hasCoarsePermission(context)) {
                    viewModel.fetchLocation()
                } else {
                    permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Lihat Lokasi Saya") }

        when (val current = state) {
            LocationUiState.Idle -> Text("Status: belum meminta lokasi.")
            LocationUiState.Loading -> {
                CircularProgressIndicator()
                Text("Status: mencari lokasi...")
            }
            is LocationUiState.Success -> {
                Text("Status: lokasi ditemukan (perkiraan).")
                Text("Latitude: " + String.format(Locale.US, "%.4f", current.latitude))
                Text("Longitude: " + String.format(Locale.US, "%.4f", current.longitude))
            }
            LocationUiState.PermissionDenied -> {
                Text(
                    "Status: izin lokasi ditolak. Anda tetap bisa mengambil buku di " +
                        "${book.pickupPoint}."
                )
                OutlinedButton(onClick = {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                    )
                }) { Text("Buka Pengaturan Aplikasi") }
            }
            LocationUiState.Unavailable -> {
                Text("Status: lokasi tidak tersedia. Pastikan layanan lokasi aktif, lalu coba lagi.")
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                }) { Text("Buka Pengaturan Lokasi") }
            }
            is LocationUiState.Error -> Text("Status: ${current.message} Silakan coba lagi.")
        }
    }
}
