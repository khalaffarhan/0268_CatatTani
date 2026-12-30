package com.example.frontend.ui.petani.panen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.components.DateField
import com.example.frontend.ui.components.DropdownField
import com.example.frontend.ui.components.EmptyView
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView
import com.example.frontend.ui.components.SearchField
import com.example.frontend.ui.components.rememberPesanSnackbar
import com.example.frontend.util.DateUtils
import com.example.frontend.util.FormatUtils
import kotlinx.coroutines.launch

@Composable
fun PanenListScreen(
    viewModel: PanenListViewModel,
    pesan: String?,
    onPesanTampil: () -> Unit,
    onTambah: (Int) -> Unit,
    onPilih: (Int) -> Unit,
    onKembali: () -> Unit
) {
    val state = viewModel.state
    val snackbar = rememberPesanSnackbar(pesan, onPesanTampil)
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Muat ulang setiap kali halaman dibuka
    LaunchedEffect(Unit) {
        viewModel.muatPilihanTanaman()
        viewModel.muat()
    }

    Scaffold(
        topBar = { AppTopBar("Panen", onBack = onKembali) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    val idTanaman = viewModel.tanamanUntukTambah()
                    if (idTanaman != null) {
                        onTambah(idTanaman)
                    } else {
                        // Gulir ke atas agar pesan pada pilihan tanaman terlihat
                        scope.launch { listState.animateScrollToItem(0) }
                    }
                },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah Panen") }
            )
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "tanaman") {
                DropdownField(
                    label = "Tanaman yang dipanen",
                    options = state.pilihanTanaman,
                    selected = state.tanaman,
                    optionLabel = { "${it.namaTanaman} (${it.namaLahan})" },
                    onSelected = viewModel::pilihTanaman,
                    error = state.errorTanaman
                )
            }
            item(key = "cari") {
                SearchField(
                    value = state.search,
                    onValueChange = viewModel::cari,
                    placeholder = "Cari nama tanaman"
                )
            }
            item(key = "dari") {
                DateField(
                    label = "Dari tanggal",
                    value = state.tanggalDari,
                    onDateSelected = viewModel::ubahTanggalDari
                )
            }
            item(key = "sampai") {
                DateField(
                    label = "Sampai tanggal",
                    value = state.tanggalSampai,
                    onDateSelected = viewModel::ubahTanggalSampai
                )
            }
            val adaRentang = state.tanggalDari.isNotEmpty() || state.tanggalSampai.isNotEmpty()
            if (adaRentang) {
                item(key = "hapus_rentang") {
                    TextButton(onClick = viewModel::hapusRentang) { Text("Hapus rentang tanggal") }
                }
            }

            when {
                state.error != null -> item(key = "error") {
                    ErrorView(state.error, onRetry = { viewModel.muat() })
                }
                state.loading && state.daftar.isEmpty() -> item(key = "loading") { LoadingView() }
                state.daftar.isEmpty() -> item(key = "kosong") {
                    EmptyView(
                        if (state.search.isBlank() && !adaRentang) "Belum ada panen"
                        else "Tidak ada panen yang cocok"
                    )
                }
                else -> items(state.daftar, key = { it.id }) { panen ->
                    Card(onClick = { onPilih(panen.id) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(panen.namaTanaman, style = MaterialTheme.typography.titleMedium)
                            Text("Tanggal panen: ${DateUtils.toDisplay(panen.tanggalPanen)}")
                            Text("Jumlah: ${FormatUtils.kg(panen.jumlahKg)}")
                            Text("Sisa belum terjual: ${FormatUtils.kg(panen.sisaKg)}")
                        }
                    }
                }
            }
        }
    }
}