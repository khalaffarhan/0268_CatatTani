package com.example.frontend.ui.petani.tanaman

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

@Composable
fun TanamanDetailScreen(
    viewModel: TanamanDetailViewModel,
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
        topBar = { AppTopBar("Detail Tanaman", onBack = onKembali) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val tanaman = state.tanaman
        when {
            state.error != null ->
                ErrorView(state.error, viewModel::muat, Modifier.padding(padding))
            state.loading || tanaman == null -> LoadingView(Modifier.padding(padding))
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(tanaman.namaTanaman, style = MaterialTheme.typography.titleLarge)
                Text("Lahan: ${tanaman.namaLahan}")
                Text("Tanggal tanam: ${DateUtils.toDisplay(tanaman.tanggalTanam)}")
                Text("Estimasi panen: ${DateUtils.toDisplay(tanaman.estimasiPanen)}")
                Text("Status: ${tanaman.status}")

                state.pesanHapus?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                AppOutlinedButton("Ubah", onClick = onUbah, enabled = !state.menghapus)
                AppDeleteButton(onClick = { konfirmasi = true }, enabled = !state.menghapus)
            }
        }
    }

    if (konfirmasi) {
        ConfirmDeleteDialog(
            message = "Tanaman ini beserta panen dan penjualan terkait akan dihapus.",
            onConfirm = {
                konfirmasi = false
                viewModel.hapus()
            },
            onDismiss = { konfirmasi = false }
        )
    }
}