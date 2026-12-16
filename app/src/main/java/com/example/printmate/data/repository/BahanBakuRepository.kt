package com.example.printmate.data.repository

import com.example.printmate.data.model.BahanBaku
import com.example.printmate.data.model.BahanBakuRequest
import com.example.printmate.data.remote.ApiService
import org.json.JSONObject

class BahanBakuRepository(private val apiService: ApiService) {

    private fun parseError(errorBody: String?, fallback: String): String {
        return try {
            if (errorBody.isNullOrBlank()) fallback
            else JSONObject(errorBody).optString("message", fallback)
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun getAll(search: String? = null): Result<List<BahanBaku>> = try {
        val response = apiService.getBahanBaku(search?.takeIf { it.isNotBlank() })
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.data ?: emptyList())
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat bahan baku")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun getById(id: Int): Result<BahanBaku> = try {
        val response = apiService.getBahanBakuById(id)
        val item = response.body()?.data
        if (response.isSuccessful && response.body()?.success == true && item != null) {
            Result.success(item)
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Bahan baku tidak ditemukan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun create(nama: String, satuan: String, stok: Int): Result<String> = try {
        val response = apiService.createBahanBaku(
            BahanBakuRequest(nama = nama, satuan = satuan, stok = stok)
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Bahan baku berhasil ditambahkan")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menambahkan bahan baku")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun update(id: Int, nama: String, satuan: String, stok: Int): Result<String> = try {
        val response = apiService.updateBahanBaku(
            id,
            BahanBakuRequest(nama = nama, satuan = satuan, stok = stok)
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Bahan baku berhasil diperbarui")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui bahan baku")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun delete(id: Int): Result<String> = try {
        val response = apiService.deleteBahanBaku(id)
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Bahan baku berhasil dihapus")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus bahan baku")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }
}
