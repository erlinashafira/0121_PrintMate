package com.example.printmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.printmate.data.model.Pelanggan
import com.example.printmate.data.repository.PelangganRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class PelangganUiState(
    val list: List<Pelanggan> = emptyList(),
    val selectedPelanggan: Pelanggan? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val namaError: String? = null,
    val noHpError: String? = null,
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
    private var searchJob: Job? = null
    private var listRequestId = 0

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadPelanggan(query)
        }
    }

    fun loadPelanggan(query: String = uiState.searchQuery) {
        val requestId = ++listRequestId
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getAll(query).fold(
                onSuccess = { data ->
                    if (requestId != listRequestId) return@fold
                    uiState = uiState.copy(isLoading = false, list = data)
                },
                onFailure = { err ->
                    if (requestId != listRequestId) return@fold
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
        alamat: String,
        onSuccess: () -> Unit
    ) {
        val cleanedNama = nama.trim().replace(Regex("\\s+"), " ")
        val cleanedNoHp = noHp.trim()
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
            !cleanedNoHp.all { it.isDigit() } -> "Nomor HP hanya boleh berisi angka"
            cleanedNoHp.length < 8 || cleanedNoHp.length > 15 -> "Nomor HP wajib 8–15 digit angka"
            else -> null
        }

        val alamatErr = when {
            cleanedAlamat.isEmpty() -> null
            cleanedAlamat.length < 5 -> "Alamat terlalu pendek, minimal 5 karakter"
            cleanedAlamat.length > 255 -> "Alamat maksimal 255 karakter"
            !hasLetterRegex.matches(cleanedAlamat) -> "Alamat harus mengandung huruf, tidak boleh angka atau simbol saja"
            else -> null
        }

        if (namaErr != null || noHpErr != null || alamatErr != null) {
            uiState = uiState.copy(
                namaError = namaErr,
                noHpError = noHpErr,
                alamatError = alamatErr,
                errorMessage = null
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                namaError = null,
                noHpError = null,
                alamatError = null,
                errorMessage = null
            )

            val result = if (idPelanggan == null || idPelanggan == 0) {
                repository.create(cleanedNama, cleanedNoHp, cleanedAlamat)
            } else {
                repository.update(idPelanggan, cleanedNama, cleanedNoHp, cleanedAlamat)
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
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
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
