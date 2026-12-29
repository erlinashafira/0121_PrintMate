package com.example.printmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.printmate.data.model.BahanBaku
import com.example.printmate.data.repository.BahanBakuRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class BahanBakuUiState(
    val list: List<BahanBaku> = emptyList(),
    val selectedBahanBaku: BahanBaku? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val namaError: String? = null,
    val satuanError: String? = null,
    val stokError: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class BahanBakuViewModel(private val repository: BahanBakuRepository) : ViewModel() {

    var uiState by mutableStateOf(BahanBakuUiState())
        private set

    private val namaBahanRegex = Regex("^[a-zA-Z0-9\\s\\-/()+]+$")
    private val satuanRegex = Regex("^[a-zA-Z\\s]+$")
    private val hasLetterRegex = Regex(".*[a-zA-Z].*")
    private var searchJob: Job? = null
    private var listRequestId = 0

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadBahanBaku(query)
        }
    }

    fun clearFormState() {
        uiState = uiState.copy(
            selectedBahanBaku = null,
            namaError = null,
            satuanError = null,
            stokError = null,
            errorMessage = null,
            successMessage = null
        )
    }

    fun loadBahanBaku(query: String = uiState.searchQuery) {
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

    fun loadBahanBakuById(id: Int) {
        if (id <= 0) {
            clearFormState()
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                namaError = null,
                satuanError = null,
                stokError = null,
                errorMessage = null
            )
            repository.getById(id).fold(
                onSuccess = { item ->
                    uiState = uiState.copy(isLoading = false, selectedBahanBaku = item)
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun saveBahanBaku(
        idBahanBaku: Int?,
        nama: String,
        satuan: String,
        stokText: String,
        onSuccess: () -> Unit
    ) {
        val cleanedNama = nama.trim().replace(Regex("\\s+"), " ")
        val cleanedSatuan = satuan.trim().replace(Regex("\\s+"), " ").lowercase()
        val cleanedStok = stokText.trim()

        val namaErr = when {
            cleanedNama.isEmpty() -> "Nama bahan baku wajib diisi"
            cleanedNama.length < 2 || cleanedNama.length > 100 -> "Nama bahan baku wajib 2–100 karakter"
            !namaBahanRegex.matches(cleanedNama) || !hasLetterRegex.matches(cleanedNama) ->
                "Wajib mengandung huruf dan tidak boleh memakai simbol khusus"
            else -> null
        }

        val satuanErr = when {
            cleanedSatuan.isEmpty() -> "Satuan wajib diisi"
            cleanedSatuan.length > 30 -> "Satuan maksimal 30 karakter"
            !satuanRegex.matches(cleanedSatuan) ->
                "Satuan hanya boleh berisi huruf (contoh: lembar, pcs, meter)"
            else -> null
        }

        val parsedStok = cleanedStok.toIntOrNull()
        val stokErr = when {
            cleanedStok.isEmpty() -> "Stok wajib diisi"
            parsedStok == null -> "Stok harus berupa angka bulat"
            parsedStok < 0 -> "Stok tidak boleh negatif"
            cleanedStok.length > 1 && cleanedStok.startsWith("0") ->
                "Format angka stok tidak valid (jangan diawali angka 0)"
            parsedStok > 999_999 -> "Stok maksimal 999.999"
            else -> null
        }

        if (namaErr != null || satuanErr != null || stokErr != null) {
            uiState = uiState.copy(
                namaError = namaErr,
                satuanError = satuanErr,
                stokError = stokErr,
                errorMessage = null
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                namaError = null,
                satuanError = null,
                stokError = null,
                errorMessage = null
            )
            val result = if (idBahanBaku == null || idBahanBaku == 0) {
                repository.create(cleanedNama, cleanedSatuan, parsedStok!!)
            } else {
                repository.update(idBahanBaku, cleanedNama, cleanedSatuan, parsedStok!!)
            }

            result.fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadBahanBaku()
                    onSuccess()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun deleteBahanBaku(idBahanBaku: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.delete(idBahanBaku).fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadBahanBaku()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    companion object {
        fun provideFactory(repository: BahanBakuRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BahanBakuViewModel(repository) as T
                }
            }
    }
}
