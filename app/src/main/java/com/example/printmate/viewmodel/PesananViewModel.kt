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
import com.example.printmate.data.repository.BahanBakuRepository
import com.example.printmate.data.repository.PelangganRepository
import com.example.printmate.data.repository.PesananRepository
import com.example.printmate.data.repository.ProdukRepository
import kotlinx.coroutines.launch

data class PesananUiState(
    val list: List<Pesanan> = emptyList(),
    val selectedPesanan: Pesanan? = null,
    val pelangganList: List<Pelanggan> = emptyList(),
    val produkTersediaList: List<Produk> = emptyList(),
    val stokBahanMap: Map<Int, Int> = emptyMap(),
    val draftItems: List<PesananItemDraft> = emptyList(),
    val searchQuery: String = "",
    val selectedFilterStatus: String = "Semua",
    val isLoading: Boolean = false,
    val pelangganError: String? = null,
    val itemProdukError: String? = null,
    val itemJumlahError: String? = null,
    val itemsError: String? = null,
    val catatanError: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val totalDraftHarga: Double get() = draftItems.sumOf { it.subtotal }
}

class PesananViewModel(
    private val pesananRepository: PesananRepository,
    private val pelangganRepository: PelangganRepository,
    private val produkRepository: ProdukRepository,
    private val bahanBakuRepository: BahanBakuRepository
) : ViewModel() {

    var uiState by mutableStateOf(PesananUiState())
        private set

    init {
        loadPesanan()
    }

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        loadPesanan(query, uiState.selectedFilterStatus)
    }

    fun onFilterStatusChange(status: String) {
        uiState = uiState.copy(selectedFilterStatus = status)
        loadPesanan(uiState.searchQuery, status)
    }

    fun clearItemErrors() {
        uiState = uiState.copy(itemProdukError = null, itemJumlahError = null, itemsError = null)
    }

    fun loadPesanan(
        query: String = uiState.searchQuery,
        status: String = uiState.selectedFilterStatus
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            pesananRepository.getAll(query, status).fold(
                onSuccess = { data ->
                    uiState = uiState.copy(isLoading = false, list = data)
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun loadDetail(pesananId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                selectedPesanan = null,
                errorMessage = null,
                successMessage = null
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
                itemProdukError = null,
                itemJumlahError = null,
                itemsError = null,
                catatanError = null,
                errorMessage = null,
                successMessage = null
            )

            val pelangganRes = pelangganRepository.getAll()
            val produkRes = produkRepository.getAll(status = "Tersedia")
            val bahanRes = bahanBakuRepository.getAll()

            val stokMap = bahanRes.getOrDefault(emptyList())
                .associate { it.idBahanBaku to it.stok.toInt() }

            uiState = uiState.copy(
                isLoading = false,
                pelangganList = pelangganRes.getOrDefault(emptyList()),
                produkTersediaList = produkRes.getOrDefault(emptyList())
                    .filter { it.status == "Tersedia" },
                stokBahanMap = stokMap,
                errorMessage = pelangganRes.exceptionOrNull()?.message
                    ?: produkRes.exceptionOrNull()?.message
                    ?: bahanRes.exceptionOrNull()?.message
            )
        }
    }

    fun remainingStockFor(idBahanBaku: Int): Int {
        val totalStock = uiState.stokBahanMap[idBahanBaku] ?: 0
        val reserved = uiState.draftItems
            .filter { it.idBahanBaku == idBahanBaku }
            .sumOf { it.jumlah }
        return (totalStock - reserved).coerceAtLeast(0)
    }

    fun addDraftItem(produk: Produk?, jumlahText: String): Boolean {
        val cleanedJumlah = jumlahText.trim()
        val parsedJumlah = cleanedJumlah.toIntOrNull()

        if (produk == null) {
            uiState = uiState.copy(itemProdukError = "Pilih produk terlebih dahulu")
            return false
        }

        val existingQty = uiState.draftItems
            .firstOrNull { it.idProduk == produk.idProduk }?.jumlah ?: 0
        val availableBeforeAdd = remainingStockFor(produk.idBahanBaku)

        val jumlahErr = when {
            cleanedJumlah.isEmpty() -> "Jumlah wajib diisi"
            parsedJumlah == null -> "Jumlah harus berupa angka bulat"
            cleanedJumlah.startsWith("0") || parsedJumlah < 1 -> "Jumlah minimal 1"
            parsedJumlah > 999_999 -> "Jumlah maksimal 999.999"
            (existingQty + parsedJumlah) < produk.minimalOrder ->
                "Minimal order produk ini ${produk.minimalOrder}"
            parsedJumlah > availableBeforeAdd ->
                "Sisa stok ${produk.namaBahanBaku} hanya $availableBeforeAdd ${produk.satuanBahanBaku}"
            else -> null
        }

        if (jumlahErr != null) {
            uiState = uiState.copy(itemProdukError = null, itemJumlahError = jumlahErr)
            return false
        }

        val updatedList = if (existingQty > 0) {
            uiState.draftItems.map { item ->
                if (item.idProduk == produk.idProduk) {
                    item.copy(jumlah = item.jumlah + parsedJumlah!!)
                } else {
                    item
                }
            }
        } else {
            uiState.draftItems + PesananItemDraft(
                idProduk = produk.idProduk,
                namaProduk = produk.nama,
                hargaSatuan = produk.harga,
                minimalOrder = produk.minimalOrder,
                idBahanBaku = produk.idBahanBaku,
                namaBahanBaku = produk.namaBahanBaku,
                satuanBahanBaku = produk.satuanBahanBaku,
                jumlah = parsedJumlah!!
            )
        }

        uiState = uiState.copy(
            draftItems = updatedList,
            itemProdukError = null,
            itemJumlahError = null,
            itemsError = null
        )
        return true
    }

    fun removeDraftItem(idProduk: Int) {
        uiState = uiState.copy(
            draftItems = uiState.draftItems.filterNot { it.idProduk == idProduk },
            itemJumlahError = null
        )
    }

    fun createPesanan(
        idPelanggan: Int,
        catatan: String,
        desainUri: String?,
        onSuccess: () -> Unit
    ) {
        val cleanedCatatan = catatan.trim().replace(Regex("\\s+"), " ")
        val pelangganErr = if (idPelanggan <= 0) "Pelanggan wajib dipilih" else null
        val itemsErr = if (uiState.draftItems.isEmpty()) "Minimal tambahkan 1 item produk" else null
        val catatanErr = if (cleanedCatatan.length > 500) "Catatan maksimal 500 karakter" else null

        if (pelangganErr != null || itemsErr != null || catatanErr != null) {
            uiState = uiState.copy(
                pelangganError = pelangganErr,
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
                itemsError = null,
                catatanError = null,
                errorMessage = null
            )

            val requestItems = uiState.draftItems.map {
                PesananItemRequest(idProduk = it.idProduk, jumlah = it.jumlah)
            }

            pesananRepository.create(
                idPelanggan = idPelanggan,
                catatan = cleanedCatatan,
                desainUri = desainUri,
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

    fun updateStatus(idPesanan: Int, status: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            pesananRepository.updateStatus(idPesanan, status).fold(
                onSuccess = { msg ->
                    uiState = uiState.copy(isLoading = false, successMessage = msg)
                    loadDetail(idPesanan)
                    loadPesanan()
                },
                onFailure = { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun deletePesanan(idPesanan: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            pesananRepository.delete(idPesanan).fold(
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

    companion object {
        fun provideFactory(
            pesananRepository: PesananRepository,
            pelangganRepository: PelangganRepository,
            produkRepository: ProdukRepository,
            bahanBakuRepository: BahanBakuRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PesananViewModel(
                        pesananRepository,
                        pelangganRepository,
                        produkRepository,
                        bahanBakuRepository
                    ) as T
                }
            }
    }
}
