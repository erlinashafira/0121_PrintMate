package com.example.printmate.data.model

import com.google.gson.annotations.SerializedName

data class Pelanggan(
    @SerializedName("id_pelanggan")
    val idPelanggan: Int = 0,
    val nama: String = "",
    @SerializedName("no_hp")
    val noHp: String = "",
    val alamat: String? = null
)

data class PelangganRequest(
    val nama: String,
    @SerializedName("no_hp")
    val noHp: String,
    val alamat: String? = null
)

data class PelangganListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<Pelanggan> = emptyList()
)

data class PelangganSingleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: Pelanggan? = null
)
