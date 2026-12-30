package com.example.frontend.ui.auth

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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppButton
import com.example.frontend.ui.components.AppTextField
import com.example.frontend.ui.components.AppTopBar

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onBerhasil: (String) -> Unit,
    onDaftar: () -> Unit
) {
    val state = viewModel.state

    LaunchedEffect(state.role) {
        state.role?.let(onBerhasil)
    }

    Scaffold(topBar = { AppTopBar("Login") }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Catat Tani", style = MaterialTheme.typography.titleLarge)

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
                isPassword = true
            )
            state.pesan?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            AppButton("Login", onClick = viewModel::login, isLoading = state.loading)
            TextButton(onClick = onDaftar, enabled = !state.loading) {
                Text("Belum punya akun? Daftar")
            }
        }
    }
}