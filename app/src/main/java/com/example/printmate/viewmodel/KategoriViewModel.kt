package com.example.printmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.printmate.data.model.Kategori
import com.example.printmate.data.repository.KategoriRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class KategoriUiState(
    val list: List<Kategori> = emptyList(),
    val selectedKategori: Kategori? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val namaError: String? = null,
    val deskripsiError: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class KategoriViewModel(private val repository: KategoriRepository) : ViewModel() {

    var uiState by mutableStateOf(KategoriUiState())
        private set

    private val namaKategoriRegex = Regex("^[a-zA-Z0-9\\s\\-/()+]+$")
    private val hasLetterRegex = Regex(".*[a-zA-Z].*")
    private var searchJob: Job? = null
    private var listRequestId = 0

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadKategori(query)
        }
    }

    fun clearFormState() {
        uiState = uiState.copy(
            selectedKategori = null,
            namaError = null,
            deskripsiError = null,
            errorMessage = null,
            successMessage = null
        )
    }

    fun loadKategori(query: String = uiState.searchQuery) {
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

    fun loadKategoriById(id: Int) {
        if (id <= 0) {
            clearFormState()
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                namaError = null,
                deskripsiError = null
            )
            repository.getById(id).fold(
                onSuccess = { item ->
                    uiState = uiState.copy(isLoading = false, selectedKategori = item)
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun saveKategori(
        idKategori: Int?,
        nama: String,
        deskripsi: String,
        onSuccess: () -> Unit
    ) {
        val cleanedNama = nama.trim().replace(Regex("\\s+"), " ")
        val cleanedDeskripsi = deskripsi.trim().replace(Regex("\\s+"), " ")

        val namaErr = when {
            cleanedNama.isEmpty() -> "Nama kategori wajib diisi"
            cleanedNama.length < 2 || cleanedNama.length > 100 -> "Nama kategori wajib 2–100 karakter"
            !namaKategoriRegex.matches(cleanedNama) || !hasLetterRegex.matches(cleanedNama) ->
                "Wajib mengandung huruf dan tidak boleh memakai simbol khusus"
            else -> null
        }

        val deskripsiErr = if (cleanedDeskripsi.length > 500) {
            "Deskripsi maksimal 500 karakter"
        } else null

        if (namaErr != null || deskripsiErr != null) {
            uiState = uiState.copy(
                namaError = namaErr,
                deskripsiError = deskripsiErr,
                errorMessage = null
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                namaError = null,
                deskripsiError = null
            )
            val result = if (idKategori == null || idKategori == 0) {
                repository.create(cleanedNama, cleanedDeskripsi)
            } else {
                repository.update(idKategori, cleanedNama, cleanedDeskripsi)
            }

            result.fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadKategori()
                    onSuccess()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun deleteKategori(idKategori: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.delete(idKategori).fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadKategori()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    companion object {
        fun provideFactory(repository: KategoriRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return KategoriViewModel(repository) as T
                }
            }
    }
}
