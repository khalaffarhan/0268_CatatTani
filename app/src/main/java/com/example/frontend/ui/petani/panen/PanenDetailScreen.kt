package com.example.frontend.ui.petani.panen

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
import com.example.frontend.util.FormatUtils

@Composable
fun PanenDetailScreen(
    viewModel: PanenDetailViewModel,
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
        topBar = { AppTopBar("Detail Panen", onBack = onKembali) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val panen = state.panen
        when {
            state.error != null ->
                ErrorView(state.error, viewModel::muat, Modifier.padding(padding))
            state.loading || panen == null -> LoadingView(Modifier.padding(padding))
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(panen.namaTanaman, style = MaterialTheme.typography.titleLarge)
                Text("Tanggal panen: ${DateUtils.toDisplay(panen.tanggalPanen)}")
                Text("Jumlah: ${FormatUtils.kg(panen.jumlahKg)}")
                Text("Sisa belum terjual: ${FormatUtils.kg(panen.sisaKg)}")
                Text("Catatan: ${panen.catatan?.ifBlank { null } ?: "-"}")

                state.pesanHapus?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                AppOutlinedButton("Ubah", onClick = onUbah, enabled = !state.menghapus)
                AppDeleteButton(onClick = { konfirmasi = true }, enabled = !state.menghapus)
            }
        }
    }

    if (konfirmasi) {
        ConfirmDeleteDialog(
            message = "Panen ini beserta penjualan terkait akan dihapus.",
            onConfirm = {
                konfirmasi = false
                viewModel.hapus()
            },
            onDismiss = { konfirmasi = false }
        )
    }
}