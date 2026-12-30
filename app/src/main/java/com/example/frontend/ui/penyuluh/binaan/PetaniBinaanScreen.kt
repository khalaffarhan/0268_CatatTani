package com.example.frontend.ui.penyuluh.binaan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.frontend.data.remote.dto.PetaniBinaanDto
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.components.EmptyView
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView
import com.example.frontend.ui.components.SearchField

@Composable
fun PetaniBinaanScreen(
    viewModel: PetaniBinaanViewModel,
    onPilih: (PetaniBinaanDto) -> Unit,
    onKembali: () -> Unit
) {
    val state = viewModel.state

    // Muat ulang setiap kali halaman dibuka
    LaunchedEffect(Unit) { viewModel.muat() }

    Scaffold(topBar = { AppTopBar("Petani Binaan", onBack = onKembali) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            SearchField(
                value = state.search,
                onValueChange = viewModel::cari,
                placeholder = "Cari nama Petani",
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            when {
                state.error != null -> ErrorView(state.error, onRetry = { viewModel.muat() })
                state.loading && state.daftar.isEmpty() -> LoadingView()
                state.daftar.isEmpty() -> EmptyView(
                    if (state.search.isBlank()) "Belum ada Petani binaan"
                    else "Tidak ada Petani binaan yang cocok"
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.daftar, key = { it.id }) { petani ->
                        Card(onClick = { onPilih(petani) }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(petani.nama, style = MaterialTheme.typography.titleMedium)
                                Text(petani.email)
                            }
                        }
                    }
                }
            }
        }
    }
}