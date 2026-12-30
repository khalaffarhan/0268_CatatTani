package com.example.frontend.ui.petani.lahan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.components.EmptyView
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView
import com.example.frontend.ui.components.SearchField
import com.example.frontend.ui.components.rememberPesanSnackbar
import com.example.frontend.util.FormatUtils

@Composable
fun LahanListScreen(
    viewModel: LahanListViewModel,
    pesan: String?,
    onPesanTampil: () -> Unit,
    onTambah: () -> Unit,
    onPilih: (Int) -> Unit,
    onKembali: () -> Unit
) {
    val state = viewModel.state
    val snackbar = rememberPesanSnackbar(pesan, onPesanTampil)

    // Muat ulang setiap kali halaman dibuka
    LaunchedEffect(Unit) { viewModel.muat() }

    Scaffold(
        topBar = { AppTopBar("Lahan", onBack = onKembali) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onTambah,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah Lahan") }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            SearchField(
                value = state.search,
                onValueChange = viewModel::cari,
                placeholder = "Cari nama lahan",
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            when {
                state.error != null -> ErrorView(state.error, onRetry = { viewModel.muat() })
                state.loading && state.daftar.isEmpty() -> LoadingView()
                state.daftar.isEmpty() -> EmptyView(
                    if (state.search.isBlank()) "Belum ada lahan"
                    else "Tidak ada lahan yang cocok"
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.daftar, key = { it.id }) { lahan ->
                        Card(onClick = { onPilih(lahan.id) }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(lahan.namaLahan, style = MaterialTheme.typography.titleMedium)
                                Text(FormatUtils.hektar(lahan.luasHa))
                                Text(lahan.lokasi)
                            }
                        }
                    }
                }
            }
        }
    }
}