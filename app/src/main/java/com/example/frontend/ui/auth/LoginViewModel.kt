package com.example.frontend.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.repository.AuthRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.launch

data class LoginState(
    val email: String = "",
    val password: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesan: String? = null,
    val loading: Boolean = false,
    val role: String? = null
)

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {

    var state by mutableStateOf(LoginState())
        private set

    fun ubahEmail(nilai: String) {
        state = state.copy(email = nilai, errors = state.errors - "email", pesan = null)
    }

    fun ubahPassword(nilai: String) {
        state = state.copy(password = nilai, errors = state.errors - "password", pesan = null)
    }

    fun login() {
        if (state.loading) return

        val errors = buildMap {
            if (state.email.isBlank()) put("email", "Email wajib diisi")
            if (state.password.isEmpty()) put("password", "Password wajib diisi")
        }
        if (errors.isNotEmpty()) {
            state = state.copy(errors = errors)
            return
        }

        state = state.copy(loading = true, pesan = null)
        viewModelScope.launch {
            state = when (val hasil = repository.login(state.email, state.password)) {
                is ApiResult.Success -> state.copy(role = hasil.data)
                is ApiResult.Error -> state.copy(
                    loading = false,
                    errors = hasil.fieldErrors,
                    // REQ-7: "Email atau password salah" berasal dari backend
                    pesan = if (hasil.fieldErrors.isEmpty()) hasil.message else null
                )
            }
        }
    }
}