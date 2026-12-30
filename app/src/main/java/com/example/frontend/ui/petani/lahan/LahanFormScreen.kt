package com.example.frontend.ui.petani.lahan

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
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView

@Composable
fun LahanFormScreen(
    viewModel: LahanFormViewModel,
    onTersimpan: (String) -> Unit,
    onKembali: () -> Unit
) {
    val state = viewModel.state
    val judul = if (viewModel.isUbah) "Ubah Lahan" else "Tambah Lahan"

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
                AppTextField(
                    value = state.nama,
                    onValueChange = viewModel::ubahNama,
                    label = "Nama lahan",
                    error = state.errors["nama_lahan"]
                )
                AppTextField(
                    value = state.luas,
                    onValueChange = viewModel::ubahLuas,
                    label = "Luas (hektar)",
                    error = state.errors["luas_ha"],
                    hint = "Contoh: 1,5",
                    keyboardType = KeyboardType.Decimal
                )
                AppTextField(
                    value = state.lokasi,
                    onValueChange = viewModel::ubahLokasi,
                    label = "Lokasi",
                    error = state.errors["lokasi"]
                )
                state.pesan?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                AppButton("Simpan", onClick = viewModel::simpan, isLoading = state.menyimpan)
            }
        }
    }
}