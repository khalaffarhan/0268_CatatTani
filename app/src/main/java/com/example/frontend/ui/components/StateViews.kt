package com.example.frontend.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
private fun Tengah(modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) { content() }
}

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Tengah(modifier) { CircularProgressIndicator() }
}

/** Untuk daftar kosong, misalnya "Belum ada lahan". */
@Composable
fun EmptyView(message: String, modifier: Modifier = Modifier) {
    Tengah(modifier) { Text(message, textAlign = TextAlign.Center) }
}

/** Untuk gagal memuat atau akses ditolak. */
@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Tengah(modifier) {
        Text(message, textAlign = TextAlign.Center)
        TextButton(onClick = onRetry) { Text("Coba lagi") }
    }
}