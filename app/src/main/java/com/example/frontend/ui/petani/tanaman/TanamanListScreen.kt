package com.example.frontend.ui.petani.tanaman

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
import com.example.frontend.ui.components.DropdownField
import com.example.frontend.util.DateUtils

@Composable
fun TanamanListScreen(
    viewModel: TanamanListViewModel,
    pesan: String?,
    onPesanTampil: () -> Unit,
    onTambah: (Int?) -> Unit,
    onPilih: (Int) -> Unit,
    onKembali: () -> Unit
) {
    val state = viewModel.state
    val snackbar = rememberPesanSnackbar(pesan, onPesanTampil)

    // Muat ulang setiap kali halaman dibuka
    LaunchedEffect(Unit) {
        viewModel.muatPilihanLahan()
        viewModel.muat()
    }

    Scaffold(
        topBar = { AppTopBar("Tanaman", onBack = onKembali) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onTambah(state.lahan?.id) },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah Tanaman") }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            SearchField(
                value = state.search,
                onValueChange = viewModel::cari,
                placeholder = "Cari nama tanaman",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            DropdownField(
                label = "Filter lahan",
                options = state.pilihanLahan,
                selected = state.lahan,
                optionLabel = { it.namaLahan },
                onSelected = viewModel::filterLahan,
                noneLabel = "Semua lahan",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when {
                state.error != null -> ErrorView(state.error, onRetry = { viewModel.muat() })
                state.loading && state.daftar.isEmpty() -> LoadingView()
                state.daftar.isEmpty() -> EmptyView(
                    if (state.search.isBlank() && state.lahan == null) "Belum ada tanaman"
                    else "Tidak ada tanaman yang cocok"
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.daftar, key = { it.id }) { tanaman ->
                        Card(onClick = { onPilih(tanaman.id) }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(tanaman.namaTanaman, style = MaterialTheme.typography.titleMedium)
                                Text("Lahan: ${tanaman.namaLahan}")
                                Text("Ditanam: ${DateUtils.toDisplay(tanaman.tanggalTanam)}")
                                Text(tanaman.status)
                            }
                        }
                    }
                }
            }
        }
    }
}