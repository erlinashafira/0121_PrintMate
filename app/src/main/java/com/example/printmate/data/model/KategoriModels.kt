package com.example.printmate.data.model

import com.google.gson.annotations.SerializedName

data class Kategori(
    @SerializedName("id_kategori") val idKategori: Int = 0,
    @SerializedName("nama") val nama: String = "",
    @SerializedName("deskripsi") val deskripsi: String? = null
)

data class KategoriRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("deskripsi") val deskripsi: String?
)

data class KategoriListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<Kategori> = emptyList()
)

data class KategoriSingleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: Kategori? = null
)

data class BasicResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null
)