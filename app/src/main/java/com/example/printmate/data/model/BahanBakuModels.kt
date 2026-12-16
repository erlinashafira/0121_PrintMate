package com.example.printmate.data.model

import com.google.gson.annotations.SerializedName

data class BahanBaku(
    @SerializedName("id_bahan_baku") val idBahanBaku: Int = 0,
    @SerializedName("nama") val nama: String = "",
    @SerializedName("satuan") val satuan: String = "",
    @SerializedName("stok") val stok: Int = 0
)

data class BahanBakuRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("satuan") val satuan: String,
    @SerializedName("stok") val stok: Int
)

data class BahanBakuListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<BahanBaku> = emptyList()
)

data class BahanBakuSingleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: BahanBaku? = null
)
