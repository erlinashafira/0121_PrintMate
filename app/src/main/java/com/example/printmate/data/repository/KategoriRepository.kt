package com.example.printmate.data.repository

import com.example.printmate.data.remote.ApiService
import com.example.printmate.data.model.Kategori
import com.example.printmate.data.model.KategoriRequest
import org.json.JSONObject

class KategoriRepository(private val apiService: ApiService) {

    private fun parseError(errorBody: String?, fallback: String): String {
        return try {
            if (errorBody.isNullOrBlank()) fallback
            else JSONObject(errorBody).optString("message", fallback)
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun getAll(search: String? = null): Result<List<Kategori>> = try {
        val response = apiService.getKategori(search?.takeIf { it.isNotBlank() })
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.data ?: emptyList())
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat kategori")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun getById(id: Int): Result<Kategori> = try {
        val response = apiService.getKategoriById(id)
        val item = response.body()?.data
        if (response.isSuccessful && response.body()?.success == true && item != null) {
            Result.success(item)
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Kategori tidak ditemukan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun create(nama: String, deskripsi: String?): Result<String> = try {
        val response = apiService.createKategori(
            KategoriRequest(nama = nama.trim(), deskripsi = deskripsi?.trim()?.ifBlank { null })
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Kategori berhasil ditambahkan")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menambahkan kategori")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun update(id: Int, nama: String, deskripsi: String?): Result<String> = try {
        val response = apiService.updateKategori(
            id,
            KategoriRequest(nama = nama.trim(), deskripsi = deskripsi?.trim()?.ifBlank { null })
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Kategori berhasil diperbarui")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui kategori")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun delete(id: Int): Result<String> = try {
        val response = apiService.deleteKategori(id)
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Kategori berhasil dihapus")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus kategori")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }
}