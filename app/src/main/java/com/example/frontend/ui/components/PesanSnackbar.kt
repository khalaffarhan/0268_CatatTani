package com.example.frontend.ui.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

/** Menampilkan pesan berhasil, misalnya "Lahan berhasil ditambahkan". */
@Composable
fun rememberPesanSnackbar(pesan: String?, onTampil: () -> Unit): SnackbarHostState {
    val host = remember { SnackbarHostState() }

    LaunchedEffect(pesan) {
        if (pesan != null) {
            host.showSnackbar(pesan)
            onTampil()
        }
    }
    return host
}