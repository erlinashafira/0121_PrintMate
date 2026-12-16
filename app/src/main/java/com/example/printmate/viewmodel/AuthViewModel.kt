package com.example.printmate.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.printmate.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val namaError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    private val namaRegex = Regex("^[a-zA-Z\\s.'-]+$")
    private val hasLetterRegex = Regex(".*[a-zA-Z].*")

    fun clearState() {
        uiState = AuthUiState()
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        val cleanedEmail = email.trim().lowercase()
        val emailErr = when {
            cleanedEmail.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(cleanedEmail).matches() -> "Format email tidak valid"
            else -> null
        }
        val passErr = when {
            password.isEmpty() -> "Kata sandi wajib diisi"
            password.length < 8 -> "Kata sandi minimal 8 karakter"
            else -> null
        }

        if (emailErr != null || passErr != null) {
            uiState = uiState.copy(emailError = emailErr, passwordError = passErr, errorMessage = null)
            return
        }

        viewModelScope.launch {
            uiState = AuthUiState(isLoading = true)
            repository.login(cleanedEmail, password).fold(
                onSuccess = {
                    uiState = AuthUiState()
                    onSuccess()
                },
                onFailure = { err ->
                    uiState = AuthUiState(errorMessage = err.message)
                }
            )
        }
    }

    fun register(
        nama: String,
        email: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        val cleanedNama = nama.trim().replace(Regex("\\s+"), " ")
        val cleanedEmail = email.trim().lowercase()

        val namaErr = when {
            cleanedNama.isEmpty() -> "Nama lengkap wajib diisi"
            cleanedNama.length < 2 || cleanedNama.length > 100 -> "Nama wajib 2–100 karakter"
            !namaRegex.matches(cleanedNama) || !hasLetterRegex.matches(cleanedNama) ->
                "Nama hanya boleh huruf, spasi, titik, petik ('), atau strip (-)"
            else -> null
        }
        val emailErr = when {
            cleanedEmail.isEmpty() -> "Email wajib diisi"
            cleanedEmail.length > 100 || !Patterns.EMAIL_ADDRESS.matcher(cleanedEmail).matches() ->
                "Format email tidak valid"
            else -> null
        }
        val passErr = when {
            password.isEmpty() -> "Kata sandi wajib diisi"
            password.length < 8 || password.length > 64 -> "Kata sandi wajib 8–64 karakter"
            password.contains(" ") -> "Kata sandi tidak boleh mengandung spasi"
            else -> null
        }
        val confirmErr = when {
            confirmPassword.isEmpty() -> "Konfirmasi kata sandi wajib diisi"
            confirmPassword != password -> "Konfirmasi kata sandi tidak cocok"
            else -> null
        }

        if (namaErr != null || emailErr != null || passErr != null || confirmErr != null) {
            uiState = uiState.copy(
                namaError = namaErr,
                emailError = emailErr,
                passwordError = passErr,
                confirmPasswordError = confirmErr,
                errorMessage = null
            )
            return
        }

        viewModelScope.launch {
            uiState = AuthUiState(isLoading = true)
            repository.register(cleanedNama, cleanedEmail, password).fold(
                onSuccess = { msg ->
                    uiState = AuthUiState(successMessage = msg)
                    onSuccess()
                },
                onFailure = { err ->
                    uiState = AuthUiState(errorMessage = err.message)
                }
            )
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            repository.logout()
            uiState = AuthUiState()
            onSuccess()
        }
    }

    companion object {
        fun provideFactory(repository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(repository) as T
                }
            }
    }
}
