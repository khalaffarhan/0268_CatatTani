package com.example.frontend.ui.petani.tanaman

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppButton
import com.example.frontend.ui.components.AppTextField
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.components.DateField
import com.example.frontend.ui.components.DropdownField
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView

@Composable
fun TanamanFormScreen(
    viewModel: TanamanFormViewModel,
    onTersimpan: (String) -> Unit,
    onKembali: () -> Unit
) {
    val state = viewModel.state
    val judul = if (viewModel.isUbah) "Ubah Tanaman" else "Tambah Tanaman"

    LaunchedEffect(state.pesanBerhasil) { state.pesanBerhasil?.let(onTersimpan) }

    Scaffold(topBar = { AppTopBar(judul, onBack = onKembali) }) { padding ->
        when {
            state.errorMuat != null ->
                ErrorView(state.errorMuat, viewModel::muat, Modifier.padding(padding))
            state.memuat -> LoadingView(Modifier.padding(padding))
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (viewModel.isUbah) {
                    // Lahan tidak bisa diganti saat mengubah tanaman
                    Text("Lahan: ${state.namaLahan}")
                } else {
                    if (state.pilihanLahan.isEmpty()) {
                        Text("Belum ada lahan. Tambahkan lahan terlebih dahulu.")
                    }
                    DropdownField(
                        label = "Lahan",
                        options = state.pilihanLahan,
                        selected = state.lahan,
                        optionLabel = { it.namaLahan },
                        onSelected = viewModel::pilihLahan,
                        error = state.errors["id_lahan"]
                    )
                }
                AppTextField(
                    value = state.nama,
                    onValueChange = viewModel::ubahNama,
                    label = "Nama tanaman",
                    error = state.errors["nama_tanaman"]
                )
                DateField(
                    label = "Tanggal tanam",
                    value = state.tanggalTanam,
                    onDateSelected = viewModel::ubahTanggalTanam,
                    error = state.errors["tanggal_tanam"]
                )
                DateField(
                    label = "Estimasi panen",
                    value = state.estimasiPanen,
                    onDateSelected = viewModel::ubahEstimasi,
                    error = state.errors["estimasi_panen"]
                )
                state.pesan?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                AppButton("Simpan", onClick = viewModel::simpan, isLoading = state.menyimpan)
            }
        }
    }
}