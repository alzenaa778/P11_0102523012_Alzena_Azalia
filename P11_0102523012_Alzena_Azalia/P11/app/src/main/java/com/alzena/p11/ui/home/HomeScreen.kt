package com.alzena.p11.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Book(val id: Int, val title: String, val pickupPoint: String)

val sampleBooks = listOf(
    Book(1, "Pemrograman Kotlin", "Meja Sirkulasi Lantai 1"),
    Book(2, "Desain Antarmuka Mobile", "Loker Buku Lobi"),
    Book(3, "Basis Data", "Ruang Baca Lantai 2")
)

@Composable
fun HomeScreen(username: String, onBookClick: (Book) -> Unit, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Halo, $username", style = MaterialTheme.typography.headlineMedium)
        Text("Pilih buku untuk melihat titik pengambilan.")
        sampleBooks.forEach { book ->
            Card(onClick = { onBookClick(book) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(book.title, style = MaterialTheme.typography.titleMedium)
                    Text(book.pickupPoint)
                }
            }
        }
        TextButton(onClick = onLogout) { Text("Keluar") }
    }
}
