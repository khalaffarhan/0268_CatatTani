package com.example.frontend.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppButton
import com.example.frontend.ui.components.AppTextField
import com.example.frontend.ui.components.AppTopBar

@Composable
fun RegisterScreen(viewModel: RegisterViewModel, onKembali: () -> Unit) {
    val state = viewModel.state

    Scaffold(topBar = { AppTopBar("Register", onBack = onKembali) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppTextField(
                value = state.nama,
                onValueChange = viewModel::ubahNama,
                label = "Nama",
                error = state.errors["nama"]
            )
            AppTextField(
                value = state.email,
                onValueChange = viewModel::ubahEmail,
                label = "Email",
                error = state.errors["email"],
                keyboardType = KeyboardType.Email
            )
            AppTextField(
                value = state.password,
                onValueChange = viewModel::ubahPassword,
                label = "Password",
                error = state.errors["password"],
                hint = "Minimal 8 karakter",
                isPassword = true
            )

            Text("Daftar sebagai", style = MaterialTheme.typography.titleMedium)
            listOf("petani" to "Petani", "penyuluh" to "Penyuluh").forEach { (nilai, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(state.role == nilai) { viewModel.ubahRole(nilai) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = state.role == nilai, onClick = { viewModel.ubahRole(nilai) })
                    Text(label)
                }
            }
            state.errors["role"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            state.pesan?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            AppButton("Daftar", onClick = viewModel::daftar, isLoading = state.loading)
        }
    }

    // REQ-3: pesan registrasi berhasil
    state.pesanBerhasil?.let { pesan ->
        AlertDialog(
            onDismissRequest = onKembali,
            title = { Text(pesan) },
            text = { Text("Silakan login dengan akun kamu.") },
            confirmButton = { TextButton(onClick = onKembali) { Text("OK") } }
        )
    }
}