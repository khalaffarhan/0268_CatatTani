package com.example.frontend.ui.petani.panen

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppButton
import com.example.frontend.ui.components.AppTextField
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.components.DateField
import com.example.frontend.ui.components.DropdownField
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView

@Composable
fun PanenFormScreen(
    viewModel: PanenFormViewModel,
    onTersimpan: (String) -> Unit,
    onKembali: () -> Unit
) {
    val state = viewModel.state
    val judul = if (viewModel.isUbah) "Ubah Panen" else "Tambah Panen"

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
                    // Tanaman tidak bisa diganti saat mengubah panen
                    Text("Tanaman: ${state.namaTanaman}")
                } else {
                    DropdownField(
                        label = "Tanaman yang dipanen",
                        options = state.pilihanTanaman,
                        selected = state.tanaman,
                        optionLabel = { "${it.namaTanaman} (${it.namaLahan})" },
                        onSelected = viewModel::pilihTanaman,
                        error = state.errors["id_tanaman"]
                    )
                }
                DateField(
                    label = "Tanggal panen",
                    value = state.tanggalPanen,
                    onDateSelected = viewModel::ubahTanggal,
                    error = state.errors["tanggal_panen"]
                )
                AppTextField(
                    value = state.jumlah,
                    onValueChange = viewModel::ubahJumlah,
                    label = "Jumlah hasil (kg)",
                    error = state.errors["jumlah_kg"],
                    hint = "Contoh: 250 atau 250,5",
                    keyboardType = KeyboardType.Decimal
                )
                AppTextField(
                    value = state.catatan,
                    onValueChange = viewModel::ubahCatatan,
                    label = "Catatan (opsional)",
                    error = state.errors["catatan"],
                    singleLine = false
                )
                state.pesan?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                AppButton("Simpan", onClick = viewModel::simpan, isLoading = state.menyimpan)
            }
        }
    }
}