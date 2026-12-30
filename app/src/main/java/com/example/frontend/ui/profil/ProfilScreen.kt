package com.example.frontend.ui.profil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppButton
import com.example.frontend.ui.components.AppOutlinedButton
import com.example.frontend.ui.components.AppTopBar

@Composable
fun ProfilScreen(
    viewModel: ProfilViewModel,
    isPetani: Boolean,
    onPilihPenyuluh: () -> Unit,
    onKembali: () -> Unit
) {
    val state = viewModel.state

    Scaffold(topBar = { AppTopBar("Profil", onBack = onKembali) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // REQ-44: Pilih Penyuluh hanya untuk Petani
            if (isPetani) AppButton("Pilih Penyuluh", onClick = onPilihPenyuluh)

            AppOutlinedButton("Logout", onClick = viewModel::logout, enabled = !state.loading)
            state.pesan?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}