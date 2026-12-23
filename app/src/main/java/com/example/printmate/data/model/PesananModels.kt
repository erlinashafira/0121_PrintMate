package com.example.printmate.data.model

import com.google.gson.annotations.SerializedName

data class DetailPesanan(
    @SerializedName("id_detail_pesanan") val idDetailPesanan: Int = 0,
    @SerializedName("id_pesanan") val idPesanan: Int = 0,
    @SerializedName("id_produk") val idProduk: Int = 0,
    @SerializedName("jumlah") val jumlah: Int = 0,
    @SerializedName("harga_satuan") val hargaSatuan: Double = 0.0,
    @SerializedName("subtotal") val subtotal: Double = 0.0,
    @SerializedName("nama_produk") val namaProduk: String = "-",
    @SerializedName("nama_bahan_baku") val namaBahanBaku: String = "-",
    @SerializedName("satuan_bahan_baku") val satuanBahanBaku: String = ""
)

data class Pesanan(
    @SerializedName("id_pesanan") val idPesanan: Int = 0,
    @SerializedName("id_pelanggan") val idPelanggan: Int = 0,
    @SerializedName("tanggal_pesan") val tanggalPesan: String? = null,
    @SerializedName("total_harga") val totalHarga: Double = 0.0,
    @SerializedName("status") val status: String = "Menunggu",
    @SerializedName("catatan") val catatan: String? = null,
    @SerializedName("desain_uri") val desainUri: String? = null,
    @SerializedName("nama_pelanggan") val namaPelanggan: String = "-",
    @SerializedName("no_hp_pelanggan") val noHpPelanggan: String = "-",
    @SerializedName("jumlah_item") val jumlahItem: Int = 0,
    @SerializedName("details") val details: List<DetailPesanan> = emptyList()
)

data class PesananItemRequest(
    @SerializedName("id_produk") val idProduk: Int,
    @SerializedName("jumlah") val jumlah: Int
)

data class PesananCreateRequest(
    @SerializedName("id_pelanggan") val idPelanggan: Int,
    @SerializedName("catatan") val catatan: String?,
    @SerializedName("desain_uri") val desainUri: String?,
    @SerializedName("items") val items: List<PesananItemRequest>
)

data class PesananStatusRequest(
    @SerializedName("status") val status: String
)

data class PesananListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<Pesanan> = emptyList()
)

data class PesananSingleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: Pesanan? = null
)

data class PesananItemDraft(
    val idProduk: Int,
    val namaProduk: String,
    val hargaSatuan: Double,
    val minimalOrder: Int,
    val idBahanBaku: Int,
    val namaBahanBaku: String,
    val satuanBahanBaku: String,
    val jumlah: Int
) {
    val subtotal: Double get() = hargaSatuan * jumlah
}
