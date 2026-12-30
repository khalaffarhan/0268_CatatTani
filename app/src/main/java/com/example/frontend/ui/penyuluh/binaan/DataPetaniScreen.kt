package com.example.frontend.ui.penyuluh.binaan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.components.DropdownField
import com.example.frontend.ui.components.EmptyView
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView

@Composable
fun DataPetaniScreen(
    viewModel: DataPetaniViewModel,
    namaPetani: String,
    onKembali: () -> Unit
) {
    val state = viewModel.state

    Scaffold(topBar = { AppTopBar(namaPetani, onBack = onKembali) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            DropdownField(
                label = "Jenis data",
                options = JenisData.entries,
                selected = state.jenis,
                optionLabel = { it.label },
                onSelected = viewModel::pilihJenis,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            when {
                state.jenis == null -> EmptyView("Pilih jenis data yang ingin dilihat")
                state.error != null -> ErrorView(state.error, onRetry = viewModel::muat)
                state.loading -> LoadingView()
                state.daftar.isEmpty() -> EmptyView("Data masih kosong")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.daftar, key = { it.id }) { item ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(item.judul, style = MaterialTheme.typography.titleMedium)
                                item.rincian.forEach { Text(it) }
                            }
                        }
                    }
                }
            }
        }
    }
}