package com.example.frontend.ui.petani.penyuluh

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppButton
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.components.EmptyView
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView
import com.example.frontend.ui.components.rememberPesanSnackbar

@Composable
fun PilihPenyuluhScreen(
    viewModel: PilihPenyuluhViewModel,
    onKembali: () -> Unit
) {
    val state = viewModel.state
    val snackbar = rememberPesanSnackbar(state.pesanBerhasil, viewModel::pesanSudahTampil)

    Scaffold(
        topBar = { AppTopBar("Pilih Penyuluh", onBack = onKembali) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        when {
            state.error != null ->
                ErrorView(state.error, viewModel::muat, Modifier.padding(padding))
            state.loading -> LoadingView(Modifier.padding(padding))
            state.daftar.isEmpty() ->
                EmptyView("Belum ada Penyuluh terdaftar", Modifier.padding(padding))
            else -> Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Penyuluh pendamping: ${state.pendamping?.nama ?: "Belum dipilih"}",
                    style = MaterialTheme.typography.titleMedium
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.daftar, key = { it.id }) { penyuluh ->
                        val terpilih = penyuluh.id == state.idTerpilih
                        Card(Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = terpilih,
                                        enabled = !state.menyimpan,
                                        role = Role.RadioButton,
                                        onClick = { viewModel.pilih(penyuluh.id) }
                                    )
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = terpilih, onClick = null)
                                Column(Modifier.padding(start = 16.dp)) {
                                    Text(penyuluh.nama, style = MaterialTheme.typography.titleMedium)
                                    Text(penyuluh.email)
                                }
                            }
                        }
                    }
                }

                state.pesanValidasi?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                AppButton("Simpan", onClick = viewModel::simpan, isLoading = state.menyimpan)
            }
        }
    }
}