package com.example.frontend.ui.petani.lahan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppDeleteButton
import com.example.frontend.ui.components.AppOutlinedButton
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.components.ConfirmDeleteDialog
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView
import com.example.frontend.ui.components.rememberPesanSnackbar
import com.example.frontend.util.DateUtils
import com.example.frontend.util.FormatUtils

@Composable
fun LahanDetailScreen(
    viewModel: LahanDetailViewModel,
    pesan: String?,
    onPesanTampil: () -> Unit,
    onUbah: () -> Unit,
    onTerhapus: (String) -> Unit,
    onKembali: () -> Unit
) {
    val state = viewModel.state
    val snackbar = rememberPesanSnackbar(pesan, onPesanTampil)
    var konfirmasi by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.muat() }
    LaunchedEffect(state.pesanTerhapus) { state.pesanTerhapus?.let(onTerhapus) }

    Scaffold(
        topBar = { AppTopBar("Detail Lahan", onBack = onKembali) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val lahan = state.lahan
        when {
            state.error != null ->
                ErrorView(state.error, viewModel::muat, Modifier.padding(padding))
            state.loading || lahan == null -> LoadingView(Modifier.padding(padding))
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(lahan.namaLahan, style = MaterialTheme.typography.titleLarge)
                Text("Luas: ${FormatUtils.hektar(lahan.luasHa)}")
                Text("Lokasi: ${lahan.lokasi}")

                Text("Daftar tanaman", style = MaterialTheme.typography.titleMedium)
                val tanaman = lahan.tanaman.orEmpty()
                if (tanaman.isEmpty()) Text("Belum ada tanaman")
                tanaman.forEach {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(it.namaTanaman, style = MaterialTheme.typography.titleMedium)
                            Text("Ditanam: ${DateUtils.toDisplay(it.tanggalTanam)}")
                            Text("Estimasi panen: ${DateUtils.toDisplay(it.estimasiPanen)}")
                        }
                    }
                }

                state.pesanHapus?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                AppOutlinedButton("Ubah", onClick = onUbah, enabled = !state.menghapus)
                AppDeleteButton(onClick = { konfirmasi = true }, enabled = !state.menghapus)
            }
        }
    }

    if (konfirmasi) {
        ConfirmDeleteDialog(
            message = "Lahan ini beserta tanaman, panen, dan penjualan terkait akan dihapus.",
            onConfirm = {
                konfirmasi = false
                viewModel.hapus()
            },
            onDismiss = { konfirmasi = false }
        )
    }
}