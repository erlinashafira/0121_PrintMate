package com.example.printmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.printmate.data.model.Kategori
import com.example.printmate.data.repository.KategoriRepository
import kotlinx.coroutines.launch

data class KategoriUiState(
    val list: List<Kategori> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class KategoriViewModel(private val repository: KategoriRepository) : ViewModel() {

    var uiState by mutableStateOf(KategoriUiState())
        private set

    init {
        loadKategori()
    }

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        loadKategori(query)
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun loadKategori(query: String = uiState.searchQuery) {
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

    fun saveKategori(
        idKategori: Int?,
        nama: String,
        deskripsi: String,
        onSuccess: () -> Unit
    ) {
        if (nama.trim().isEmpty()) {
            uiState = uiState.copy(errorMessage = "Nama kategori wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = if (idKategori == null || idKategori == 0) {
                repository.create(nama, deskripsi)
            } else {
                repository.update(idKategori, nama, deskripsi)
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
}