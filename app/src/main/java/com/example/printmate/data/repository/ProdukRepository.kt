package com.example.printmate.data.repository

import com.example.printmate.data.model.Produk
import com.example.printmate.data.model.ProdukRequest
import com.example.printmate.data.remote.ApiService
import org.json.JSONObject

class ProdukRepository(private val apiService: ApiService) {

    private fun parseError(errorBody: String?, fallback: String): String {
        return try {
            if (errorBody.isNullOrBlank()) fallback
            else JSONObject(errorBody).optString("message", fallback)
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun getAll(
        search: String? = null,
        idKategori: Int? = null,
        status: String? = null
    ): Result<List<Produk>> = try {
        val response = apiService.getProduk(
            search = search?.takeIf { it.isNotBlank() },
            idKategori = idKategori?.takeIf { it > 0 },
            status = status?.takeIf { it.isNotBlank() }
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.data ?: emptyList())
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat produk")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun getById(id: Int): Result<Produk> = try {
        val response = apiService.getProdukById(id)
        val item = response.body()?.data
        if (response.isSuccessful && response.body()?.success == true && item != null) {
            Result.success(item)
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Produk tidak ditemukan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun create(
        idKategori: Int,
        idBahanBaku: Int,
        nama: String,
        deskripsi: String,
        harga: Double,
        minimalOrder: Int,
        status: String
    ): Result<String> = try {
        val response = apiService.createProduk(
            ProdukRequest(
                idKategori = idKategori,
                idBahanBaku = idBahanBaku,
                nama = nama,
                deskripsi = deskripsi.takeIf { it.isNotBlank() },
                harga = harga,
                minimalOrder = minimalOrder,
                status = status
            )
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Produk berhasil ditambahkan")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menambahkan produk")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun update(
        id: Int,
        idKategori: Int,
        idBahanBaku: Int,
        nama: String,
        deskripsi: String,
        harga: Double,
        minimalOrder: Int,
        status: String
    ): Result<String> = try {
        val response = apiService.updateProduk(
            id,
            ProdukRequest(
                idKategori = idKategori,
                idBahanBaku = idBahanBaku,
                nama = nama,
                deskripsi = deskripsi.takeIf { it.isNotBlank() },
                harga = harga,
                minimalOrder = minimalOrder,
                status = status
            )
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Produk berhasil diperbarui")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui produk")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun delete(id: Int): Result<String> = try {
        val response = apiService.deleteProduk(id)
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Produk berhasil dihapus")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus produk")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }
}
