package com.example.printmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.printmate.data.model.Pelanggan
import com.example.printmate.data.repository.PelangganRepository
import kotlinx.coroutines.launch

data class PelangganUiState(
    val list: List<Pelanggan> = emptyList(),
    val selectedPelanggan: Pelanggan? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val namaError: String? = null,
    val noHpError: String? = null,
    val emailError: String? = null,
    val alamatError: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class PelangganViewModel(
    private val repository: PelangganRepository
) : ViewModel() {

    var uiState by mutableStateOf(PelangganUiState())
        private set

    private val namaPelangganRegex = Regex("^[a-zA-Z0-9\\s.'\\-,()&]+$")
    private val hasLetterRegex = Regex(".*[a-zA-Z].*")
    private val noHpRegex = Regex("^(?:\\+62|62|0)8[1-9][0-9]{7,11}$")
    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")

    init {
        loadPelanggan()
    }

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        loadPelanggan(query)
    }

    fun loadPelanggan(query: String = uiState.searchQuery) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getAll(query).fold(
                onSuccess = { data ->
                    uiState = uiState.copy(isLoading = false, list = data)
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun loadFormData(pelangganId: Int) {
        uiState = uiState.copy(
            selectedPelanggan = null,
            namaError = null,
            noHpError = null,
            emailError = null,
            alamatError = null,
            errorMessage = null
        )

        if (pelangganId <= 0) return

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getById(pelangganId).fold(
                onSuccess = { item ->
                    uiState = uiState.copy(isLoading = false, selectedPelanggan = item)
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun savePelanggan(
        idPelanggan: Int?,
        nama: String,
        noHp: String,
        email: String,
        alamat: String,
        onSuccess: () -> Unit
    ) {
        val cleanedNama = nama.trim().replace(Regex("\\s+"), " ")
        val cleanedNoHp = noHp.trim().replace(Regex("[\\s\\-()]"), "")
        val cleanedEmail = email.trim().lowercase()
        val cleanedAlamat = alamat.trim().replace(Regex("\\s+"), " ")

        val namaErr = when {
            cleanedNama.isEmpty() -> "Nama pelanggan wajib diisi"
            cleanedNama.length < 2 || cleanedNama.length > 100 -> "Nama pelanggan wajib 2–100 karakter"
            !namaPelangganRegex.matches(cleanedNama) || !hasLetterRegex.matches(cleanedNama) ->
                "Wajib mengandung huruf dan tidak boleh memakai simbol khusus"
            else -> null
        }

        val noHpErr = when {
            cleanedNoHp.isEmpty() -> "Nomor HP wajib diisi"
            !noHpRegex.matches(cleanedNoHp) -> "Gunakan format valid, contoh: 081234567890 atau +6281234567890"
            else -> null
        }

        val emailErr = when {
            cleanedEmail.isEmpty() -> null
            cleanedEmail.length > 100 || !emailRegex.matches(cleanedEmail) -> "Format email tidak valid"
            else -> null
        }

        val alamatErr = when {
            cleanedAlamat.isEmpty() -> null
            cleanedAlamat.length < 5 || cleanedAlamat.length > 255 -> "Alamat wajib 5–255 karakter"
            !hasLetterRegex.matches(cleanedAlamat) -> "Alamat wajib mengandung huruf"
            else -> null
        }

        if (namaErr != null || noHpErr != null || emailErr != null || alamatErr != null) {
            uiState = uiState.copy(
                namaError = namaErr,
                noHpError = noHpErr,
                emailError = emailErr,
                alamatError = alamatErr,
                errorMessage = null
            )
            return
        }

        val normalizedNoHp = cleanedNoHp.replace(Regex("^\\+?62"), "0")

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                namaError = null,
                noHpError = null,
                emailError = null,
                alamatError = null,
                errorMessage = null
            )

            val result = if (idPelanggan == null || idPelanggan == 0) {
                repository.create(cleanedNama, normalizedNoHp, cleanedEmail, cleanedAlamat)
            } else {
                repository.update(idPelanggan, cleanedNama, normalizedNoHp, cleanedEmail, cleanedAlamat)
            }

            result.fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadPelanggan()
                    onSuccess()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun deletePelanggan(idPelanggan: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.delete(idPelanggan).fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadPelanggan()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    companion object {
        fun provideFactory(repository: PelangganRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PelangganViewModel(repository) as T
                }
            }
    }
}
