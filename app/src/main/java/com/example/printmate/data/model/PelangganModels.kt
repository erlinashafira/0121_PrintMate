package com.example.printmate.data.model

import com.google.gson.annotations.SerializedName

data class Pelanggan(
    @SerializedName("id_pelanggan") val idPelanggan: Int = 0,
    @SerializedName("nama") val nama: String = "",
    @SerializedName("no_hp") val noHp: String = "",
    @SerializedName("email") val email: String? = null,
    @SerializedName("alamat") val alamat: String? = null
)

data class PelangganRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("no_hp") val noHp: String,
    @SerializedName("email") val email: String?,
    @SerializedName("alamat") val alamat: String?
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
