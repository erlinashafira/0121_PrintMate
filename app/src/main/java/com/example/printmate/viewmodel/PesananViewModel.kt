package com.example.printmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.printmate.data.model.Pelanggan
import com.example.printmate.data.model.Pesanan
import com.example.printmate.data.model.PesananItemDraft
import com.example.printmate.data.model.PesananItemRequest
import com.example.printmate.data.model.Produk
import com.example.printmate.data.repository.PelangganRepository
import com.example.printmate.data.repository.PesananRepository
import com.example.printmate.data.repository.ProdukRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class PesananUiState(
    val list: List<Pesanan> = emptyList(),
    val selectedPesanan: Pesanan? = null,
    val pelangganList: List<Pelanggan> = emptyList(),
    val produkTersediaList: List<Produk> = emptyList(),
    val draftItems: List<PesananItemDraft> = emptyList(),
    val searchQuery: String = "",
    val selectedFilterStatus: String = "Semua",
    val isLoading: Boolean = false,
    val pelangganError: String? = null,
    val tanggalTargetError: String? = null,
    val itemProdukError: String? = null,
    val itemJumlahError: String? = null,
    val itemsError: String? = null,
    val catatanError: String? = null,
    val statusError: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val totalDraftHarga: Double get() = draftItems.sumOf { it.subtotal }
}

class PesananViewModel(
    private val pesananRepository: PesananRepository,
    private val pelangganRepository: PelangganRepository,
    private val produkRepository: ProdukRepository
) : ViewModel() {

    var uiState by mutableStateOf(PesananUiState())
        private set

    private val validStatuses = setOf("Diterima", "Produksi", "Selesai", "Diambil")
    private val isoDateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private var nextLocalId = 0L
    private var searchJob: Job? = null
    private var listRequestId = 0

    private fun todayIsoDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Calendar.getInstance().time)
    }

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadPesanan(query, uiState.selectedFilterStatus)
        }
    }

    fun onFilterStatusChange(status: String) {
        searchJob?.cancel()
        uiState = uiState.copy(selectedFilterStatus = status)
        loadPesanan(uiState.searchQuery, status)
    }

    fun clearItemErrors() {
        uiState = uiState.copy(itemProdukError = null, itemJumlahError = null, itemsError = null)
    }

    fun clearTanggalTargetError() {
        uiState = uiState.copy(tanggalTargetError = null)
    }

    fun clearPelangganError() {
        uiState = uiState.copy(pelangganError = null)
    }

    fun loadPesanan(
        query: String = uiState.searchQuery,
        status: String = uiState.selectedFilterStatus
    ) {
        val requestId = ++listRequestId
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            pesananRepository.getAll(query, status).fold(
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

    fun loadDetail(pesananId: Int, keepState: Boolean = false) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                selectedPesanan = if (keepState) uiState.selectedPesanan else null,
                tanggalTargetError = null,
                catatanError = null,
                statusError = null,
                errorMessage = null,
                successMessage = if (keepState) uiState.successMessage else null
            )
            pesananRepository.getById(pesananId).fold(
                onSuccess = { order ->
                    uiState = uiState.copy(isLoading = false, selectedPesanan = order)
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun loadFormData() {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                draftItems = emptyList(),
                pelangganError = null,
                tanggalTargetError = null,
                itemProdukError = null,
                itemJumlahError = null,
                itemsError = null,
                catatanError = null,
                errorMessage = null,
                successMessage = null
            )

            val pelangganRes = pelangganRepository.getAll()
            val produkRes = produkRepository.getAll(status = "Tersedia")

            uiState = uiState.copy(
                isLoading = false,
                pelangganList = pelangganRes.getOrDefault(emptyList()),
                produkTersediaList = produkRes.getOrDefault(emptyList())
                    .filter { it.status == "Tersedia" },
                errorMessage = pelangganRes.exceptionOrNull()?.message
                    ?: produkRes.exceptionOrNull()?.message
            )
        }
    }

    fun addDraftItem(
        produk: Produk?,
        jumlahText: String,
        pathGambarDesain: String?
    ): Boolean {
        val cleanedJumlah = jumlahText.trim()
        val parsedJumlah = cleanedJumlah.toIntOrNull()

        if (produk == null) {
            uiState = uiState.copy(itemProdukError = "Pilih produk terlebih dahulu")
            return false
        }

        val jumlahErr = when {
            cleanedJumlah.isEmpty() -> "Jumlah wajib diisi"
            parsedJumlah == null -> "Jumlah harus berupa angka bulat"
            cleanedJumlah.startsWith("0") || parsedJumlah < 1 -> "Jumlah minimal 1"
            parsedJumlah > 999_999 -> "Jumlah maksimal 999.999"
            parsedJumlah < produk.minimalOrder ->
                "Minimal order produk ini ${produk.minimalOrder}"
            else -> null
        }

        if (jumlahErr != null) {
            uiState = uiState.copy(itemProdukError = null, itemJumlahError = jumlahErr)
            return false
        }

        val newItem = PesananItemDraft(
            localId = ++nextLocalId,
            idProduk = produk.idProduk,
            namaProduk = produk.nama,
            hargaSatuan = produk.harga,
            minimalOrder = produk.minimalOrder,
            jumlah = parsedJumlah!!,
            pathGambarDesain = pathGambarDesain
        )

        uiState = uiState.copy(
            draftItems = uiState.draftItems + newItem,
            itemProdukError = null,
            itemJumlahError = null,
            itemsError = null
        )
        return true
    }

    fun removeDraftItem(localId: Long) {
        uiState = uiState.copy(
            draftItems = uiState.draftItems.filterNot { it.localId == localId },
            itemJumlahError = null
        )
    }

    fun createPesanan(
        idPelanggan: Int,
        tanggalTarget: String,
        catatan: String,
        onSuccess: () -> Unit
    ) {
        val cleanedTanggal = tanggalTarget.trim()
        val cleanedCatatan = catatan.trim().replace(Regex("\\s+"), " ")
        val today = todayIsoDate()

        val pelangganErr = if (idPelanggan <= 0) "Pelanggan wajib dipilih" else null
        val tanggalLama = uiState.selectedPesanan?.tanggalTarget?.take(10)
        val tanggalErr = when {
            cleanedTanggal.isEmpty() -> "Tanggal target selesai wajib diisi"
            !isoDateRegex.matches(cleanedTanggal) -> "Format tanggal tidak valid"
            cleanedTanggal != tanggalLama && cleanedTanggal < todayIsoDate() ->
                "Tanggal target tidak boleh sebelum hari ini"
            else -> null
        }
        val itemsErr = if (uiState.draftItems.isEmpty()) "Minimal tambahkan 1 baris produk" else null
        val catatanErr = if (cleanedCatatan.length > 500) "Catatan maksimal 500 karakter" else null

        if (pelangganErr != null || tanggalErr != null || itemsErr != null || catatanErr != null) {
            uiState = uiState.copy(
                pelangganError = pelangganErr,
                tanggalTargetError = tanggalErr,
                itemsError = itemsErr,
                catatanError = catatanErr,
                errorMessage = null
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                pelangganError = null,
                tanggalTargetError = null,
                itemsError = null,
                catatanError = null,
                errorMessage = null
            )

            val requestItems = uiState.draftItems.map {
                PesananItemRequest(
                    idProduk = it.idProduk,
                    jumlah = it.jumlah,
                    pathGambarDesain = it.pathGambarDesain
                )
            }

            pesananRepository.create(
                idPelanggan = idPelanggan,
                tanggalTarget = cleanedTanggal,
                catatan = cleanedCatatan,
                items = requestItems
            ).fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadPesanan()
                    onSuccess()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun updatePesanan(
        idPesanan: Int,
        tanggalTarget: String,
        status: String,
        catatan: String
    ) {
        val cleanedTanggal = tanggalTarget.trim()
        val cleanedCatatan = catatan.trim().replace(Regex("\\s+"), " ")

        val tanggalErr = when {
            cleanedTanggal.isEmpty() -> "Tanggal target selesai wajib diisi"
            !isoDateRegex.matches(cleanedTanggal) -> "Format tanggal tidak valid"
            else -> null
        }
        val statusErr = if (status !in validStatuses) "Status pesanan tidak valid" else null
        val catatanErr = if (cleanedCatatan.length > 500) "Catatan maksimal 500 karakter" else null

        if (tanggalErr != null || statusErr != null || catatanErr != null) {
            uiState = uiState.copy(
                tanggalTargetError = tanggalErr,
                statusError = statusErr,
                catatanError = catatanErr,
                errorMessage = null
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                tanggalTargetError = null,
                statusError = null,
                catatanError = null,
                errorMessage = null,
                successMessage = null
            )
            pesananRepository.update(
                idPesanan = idPesanan,
                tanggalTarget = cleanedTanggal,
                status = status,
                catatan = cleanedCatatan
            ).fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadDetail(idPesanan, keepState = true)
                    loadPesanan()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun deletePesanan(idPesanan: Int, onSuccess: (List<String>) -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)

            // Ambil path gambar dulu (jika ada) sebelum data di server dihapus
            val imagePaths = pesananRepository.getById(idPesanan)
                .getOrNull()
                ?.details
                ?.mapNotNull { it.pathGambarDesain }
                ?: emptyList()

            pesananRepository.delete(idPesanan).fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadPesanan()
                    onSuccess(imagePaths)
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }


    companion object {
        fun provideFactory(
            pesananRepository: PesananRepository,
            pelangganRepository: PelangganRepository,
            produkRepository: ProdukRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PesananViewModel(
                        pesananRepository,
                        pelangganRepository,
                        produkRepository
                    ) as T
                }
            }
    }
}
