package com.example.printmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.printmate.data.model.BahanBaku
import com.example.printmate.data.model.Kategori
import com.example.printmate.data.model.Produk
import com.example.printmate.data.repository.BahanBakuRepository
import com.example.printmate.data.repository.KategoriRepository
import com.example.printmate.data.repository.ProdukRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ProdukUiState(
    val list: List<Produk> = emptyList(),
    val kategoriList: List<Kategori> = emptyList(),
    val bahanBakuList: List<BahanBaku> = emptyList(),
    val selectedProduk: Produk? = null,
    val searchQuery: String = "",
    val selectedFilterKategoriId: Int = 0, // 0 = Semua Kategori
    val isLoading: Boolean = false,
    val kategoriError: String? = null,
    val bahanBakuError: String? = null,
    val namaError: String? = null,
    val hargaError: String? = null,
    val minimalOrderError: String? = null,
    val deskripsiError: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProdukViewModel(
    private val produkRepository: ProdukRepository,
    private val kategoriRepository: KategoriRepository,
    private val bahanBakuRepository: BahanBakuRepository
) : ViewModel() {

    var uiState by mutableStateOf(ProdukUiState())
        private set

    private val namaProdukRegex = Regex("^[a-zA-Z0-9\\s\\-/()+]+$")
    private val hasLetterRegex = Regex(".*[a-zA-Z].*")
    private var searchJob: Job? = null
    private var listRequestId = 0

    fun loadInitialList() {
        val requestId = ++listRequestId
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val katRes = kategoriRepository.getAll()
            val prodRes = produkRepository.getAll(
                search = uiState.searchQuery,
                idKategori = uiState.selectedFilterKategoriId
            )
            if (requestId != listRequestId) {
                katRes.getOrNull()?.let { data ->
                    uiState = uiState.copy(kategoriList = data)
                }
                return@launch
            }
            uiState = uiState.copy(
                isLoading = false,
                kategoriList = katRes.getOrDefault(uiState.kategoriList),
                list = prodRes.getOrDefault(emptyList()),
                errorMessage = prodRes.exceptionOrNull()?.message
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadProduk(query, uiState.selectedFilterKategoriId)
        }
    }

    fun onFilterKategoriChange(idKategori: Int) {
        searchJob?.cancel()
        uiState = uiState.copy(selectedFilterKategoriId = idKategori)
        loadProduk(uiState.searchQuery, idKategori)
    }

    fun loadProduk(
        query: String = uiState.searchQuery,
        idKategori: Int = uiState.selectedFilterKategoriId
    ) {
        val requestId = ++listRequestId
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            produkRepository.getAll(query, idKategori).fold(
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

    fun loadFormData(produkId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                selectedProduk = null,
                kategoriError = null,
                bahanBakuError = null,
                namaError = null,
                hargaError = null,
                minimalOrderError = null,
                deskripsiError = null,
                errorMessage = null
            )

            val kategoriResult = kategoriRepository.getAll()
            val bahanResult = bahanBakuRepository.getAll()
            val produkResult = if (produkId > 0) produkRepository.getById(produkId) else null

            uiState = uiState.copy(
                isLoading = false,
                kategoriList = kategoriResult.getOrDefault(emptyList()),
                bahanBakuList = bahanResult.getOrDefault(emptyList()),
                selectedProduk = produkResult?.getOrNull(),
                errorMessage = produkResult?.exceptionOrNull()?.message
                    ?: kategoriResult.exceptionOrNull()?.message
                    ?: bahanResult.exceptionOrNull()?.message
            )
        }
    }

    fun saveProduk(
        idProduk: Int?,
        idKategori: Int,
        idBahanBaku: Int,
        nama: String,
        deskripsi: String,
        hargaText: String,
        minimalOrderText: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val cleanedNama = nama.trim().replace(Regex("\\s+"), " ")
        val cleanedDeskripsi = deskripsi.trim().replace(Regex("\\s+"), " ")
        val cleanedHarga = hargaText.trim()
        val cleanedMinOrder = minimalOrderText.trim()

        val katErr = if (idKategori <= 0) "Kategori wajib dipilih" else null
        val bahanErr = if (idBahanBaku <= 0) "Bahan baku wajib dipilih" else null

        val namaErr = when {
            cleanedNama.isEmpty() -> "Nama produk wajib diisi"
            cleanedNama.length < 2 || cleanedNama.length > 150 -> "Nama produk wajib 2–150 karakter"
            !namaProdukRegex.matches(cleanedNama) || !hasLetterRegex.matches(cleanedNama) ->
                "Wajib mengandung huruf dan tidak boleh memakai simbol khusus"
            else -> null
        }

        val parsedHarga = cleanedHarga.toLongOrNull()
        val hargaErr = when {
            cleanedHarga.isEmpty() -> "Harga produk wajib diisi"
            parsedHarga == null -> "Harga harus berupa angka"
            cleanedHarga.startsWith("0") -> "Format harga tidak valid"
            parsedHarga < 1L -> "Harga harus lebih dari 0"
            parsedHarga > 100_000_000L -> "Harga maksimal Rp 100.000.000"
            else -> null
        }

        val parsedMinOrder = cleanedMinOrder.toIntOrNull()
        val minOrderErr = when {
            cleanedMinOrder.isEmpty() -> "Minimal order wajib diisi"
            parsedMinOrder == null -> "Minimal order harus berupa angka bulat"
            cleanedMinOrder.startsWith("0") || parsedMinOrder < 1 -> "Minimal order minimal 1"
            parsedMinOrder > 999_999 -> "Minimal order maksimal 999.999"
            else -> null
        }

        val deskripsiErr = if (cleanedDeskripsi.length > 500) {
            "Deskripsi maksimal 500 karakter"
        } else null

        if (katErr != null || bahanErr != null || namaErr != null ||
            hargaErr != null || minOrderErr != null || deskripsiErr != null
        ) {
            uiState = uiState.copy(
                kategoriError = katErr,
                bahanBakuError = bahanErr,
                namaError = namaErr,
                hargaError = hargaErr,
                minimalOrderError = minOrderErr,
                deskripsiError = deskripsiErr,
                errorMessage = null
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                kategoriError = null,
                bahanBakuError = null,
                namaError = null,
                hargaError = null,
                minimalOrderError = null,
                deskripsiError = null,
                errorMessage = null
            )

            val result = if (idProduk == null || idProduk == 0) {
                produkRepository.create(
                    idKategori = idKategori,
                    idBahanBaku = idBahanBaku,
                    nama = cleanedNama,
                    deskripsi = cleanedDeskripsi,
                    harga = parsedHarga!!.toDouble(),
                    minimalOrder = parsedMinOrder!!,
                    status = status
                )
            } else {
                produkRepository.update(
                    id = idProduk,
                    idKategori = idKategori,
                    idBahanBaku = idBahanBaku,
                    nama = cleanedNama,
                    deskripsi = cleanedDeskripsi,
                    harga = parsedHarga!!.toDouble(),
                    minimalOrder = parsedMinOrder!!,
                    status = status
                )
            }

            result.fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadProduk()
                    onSuccess()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun deleteProduk(idProduk: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            produkRepository.delete(idProduk).fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadProduk()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    companion object {
        fun provideFactory(
            produkRepository: ProdukRepository,
            kategoriRepository: KategoriRepository,
            bahanBakuRepository: BahanBakuRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProdukViewModel(
                        produkRepository,
                        kategoriRepository,
                        bahanBakuRepository
                    ) as T
                }
            }
    }
}
