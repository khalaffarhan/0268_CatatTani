package com.example.frontend.ui.auth

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.repository.AuthRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.launch

data class RegisterState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val role: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesan: String? = null,
    val loading: Boolean = false,
    val pesanBerhasil: String? = null
)

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {

    var state by mutableStateOf(RegisterState())
        private set

    fun ubahNama(v: String) {
        state = state.copy(nama = v, errors = state.errors - "nama")
    }

    fun ubahEmail(v: String) {
        state = state.copy(email = v, errors = state.errors - "email")
    }

    fun ubahPassword(v: String) {
        state = state.copy(password = v, errors = state.errors - "password")
    }

    fun ubahRole(v: String) {
        state = state.copy(role = v, errors = state.errors - "role")
    }

    // Aturan disamakan dengan validator backend (REQ-2)
    private fun validasi() = buildMap {
        val nama = state.nama.trim()
        val email = state.email.trim()
        if (nama.isEmpty()) put("nama", "Nama wajib diisi")
        else if (nama.length > 100) put("nama", "Nama maksimal 100 karakter")

        if (email.isEmpty()) put("email", "Email wajib diisi")
        else if (email.length > 150 || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            put("email", "Format email tidak valid")
        }

        if (state.password.length < 8) put("password", "Password minimal 8 karakter")
        else if (state.password.toByteArray().size > 72) put("password", "Password terlalu panjang")

        if (state.role.isEmpty()) put("role", "Role wajib dipilih")
    }

    fun daftar() {
        if (state.loading) return

        val errors = validasi()
        if (errors.isNotEmpty()) {
            state = state.copy(errors = errors)
            return
        }

        state = state.copy(loading = true, pesan = null)
        viewModelScope.launch {
            val hasil = repository.register(state.nama, state.email, state.password, state.role)
            state = when (hasil) {
                is ApiResult.Success -> state.copy(pesanBerhasil = hasil.message)
                is ApiResult.Error -> state.copy(
                    loading = false,
                    errors = hasil.fieldErrors,
                    pesan = if (hasil.fieldErrors.isEmpty()) hasil.message else null
                )
            }
        }
    }
}