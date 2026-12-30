package com.example.frontend.ui.petani.jurnal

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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.components.DateField
import com.example.frontend.ui.components.EmptyView
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView
import com.example.frontend.ui.components.SearchField
import com.example.frontend.ui.components.rememberPesanSnackbar
import com.example.frontend.util.DateUtils

@Composable
fun JurnalListScreen(
    viewModel: JurnalListViewModel,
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
        topBar = { AppTopBar("Jurnal Harian", onBack = onKembali) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onTambah,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah Jurnal Harian") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "cari") {
                SearchField(
                    value = state.search,
                    onValueChange = viewModel::cari,
                    placeholder = "Cari kata kunci"
                )
            }
            item(key = "tanggal") {
                DateField(
                    label = "Tanggal",
                    value = state.tanggal,
                    onDateSelected = viewModel::filterTanggal
                )
            }
            if (state.tanggal.isNotEmpty()) {
                item(key = "hapus_tanggal") {
                    TextButton(onClick = { viewModel.filterTanggal("") }) { Text("Hapus tanggal") }
                }
            }

            when {
                state.error != null -> item(key = "error") {
                    ErrorView(state.error, onRetry = { viewModel.muat() })
                }
                state.loading && state.daftar.isEmpty() -> item(key = "loading") { LoadingView() }
                state.daftar.isEmpty() -> item(key = "kosong") {
                    EmptyView(
                        if (state.search.isBlank() && state.tanggal.isEmpty()) {
                            "Belum ada jurnal harian"
                        } else {
                            "Tidak ada jurnal harian yang cocok"
                        }
                    )
                }
                else -> items(state.daftar, key = { it.id }) { jurnal ->
                    Card(onClick = { onPilih(jurnal.id) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(jurnal.judul, style = MaterialTheme.typography.titleMedium)
                            Text(DateUtils.toDisplay(jurnal.tanggal))
                            jurnal.namaLahan?.let { Text("Lahan: $it") }
                        }
                    }
                }
            }
        }
    }
}