package com.example.printmate.data.model

import com.google.gson.annotations.SerializedName

data class Produk(
    @SerializedName("id_produk") val idProduk: Int = 0,
    @SerializedName("id_kategori") val idKategori: Int = 0,
    @SerializedName("id_bahan_baku") val idBahanBaku: Int = 0,
    @SerializedName("nama") val nama: String = "",
    @SerializedName("deskripsi") val deskripsi: String? = null,
    @SerializedName("harga") val harga: Double = 0.0,
    @SerializedName("minimal_order") val minimalOrder: Int = 1,
    @SerializedName("status") val status: String = "Tersedia",
    @SerializedName("nama_kategori") val namaKategori: String = "-",
    @SerializedName("nama_bahan_baku") val namaBahanBaku: String = "-",
    @SerializedName("satuan_bahan_baku") val satuanBahanBaku: String = ""
)

data class ProdukRequest(
    @SerializedName("id_kategori") val idKategori: Int,
    @SerializedName("id_bahan_baku") val idBahanBaku: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("deskripsi") val deskripsi: String?,
    @SerializedName("harga") val harga: Double,
    @SerializedName("minimal_order") val minimalOrder: Int,
    @SerializedName("status") val status: String
)

data class ProdukListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<Produk> = emptyList()
)

data class ProdukSingleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: Produk? = null
)
