package com.example.printmate.data.model

import com.google.gson.annotations.SerializedName

data class Pesanan(
    @SerializedName("id_pesanan")
    val idPesanan: Int = 0,
    @SerializedName("id_pelanggan")
    val idPelanggan: Int = 0,
    @SerializedName("nama_pelanggan")
    val namaPelanggan: String = "",
    @SerializedName("no_hp_pelanggan")
    val noHpPelanggan: String = "",
    @SerializedName("alamat_pelanggan")
    val alamatPelanggan: String? = null,
    @SerializedName("tanggal_pesan")
    val tanggalPesan: String? = null,
    @SerializedName("tanggal_target")
    val tanggalTarget: String = "",
    val status: String = "Diterima",
    val catatan: String? = null,
    @SerializedName("total_harga")
    val totalHarga: Double = 0.0,
    @SerializedName("jumlah_item")
    val jumlahItem: Int = 0,
    @SerializedName(value = "detail_pesanan", alternate = ["details"])
    val details: List<DetailPesanan> = emptyList()
)

data class DetailPesanan(
    @SerializedName("id_detail")
    val idDetail: Int = 0,
    @SerializedName("id_pesanan")
    val idPesanan: Int = 0,
    @SerializedName("id_produk")
    val idProduk: Int = 0,
    @SerializedName("nama_produk")
    val namaProduk: String = "",
    val jumlah: Int = 0,
    @SerializedName("harga_satuan")
    val hargaSatuan: Double = 0.0,
    val subtotal: Double = 0.0,
    @SerializedName("path_gambar_desain")
    val pathGambarDesain: String? = null
)

data class PesananItemDraft(
    val localId: Long,
    val idProduk: Int,
    val namaProduk: String,
    val hargaSatuan: Double,
    val minimalOrder: Int,
    val jumlah: Int,
    val pathGambarDesain: String? = null
) {
    val subtotal: Double get() = hargaSatuan * jumlah
}

data class PesananItemRequest(
    @SerializedName("id_produk")
    val idProduk: Int,
    val jumlah: Int,
    @SerializedName("path_gambar_desain")
    val pathGambarDesain: String? = null
)

data class CreatePesananRequest(
    @SerializedName("id_pelanggan")
    val idPelanggan: Int,
    @SerializedName("tanggal_target")
    val tanggalTarget: String,
    val catatan: String? = null,
    val items: List<PesananItemRequest>
)

data class UpdatePesananRequest(
    @SerializedName("tanggal_target")
    val tanggalTarget: String,
    val status: String,
    val catatan: String? = null
)
