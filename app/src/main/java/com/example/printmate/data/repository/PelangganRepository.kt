package com.example.printmate.data.repository

import com.example.printmate.data.model.Pelanggan
import com.example.printmate.data.model.PelangganRequest
import com.example.printmate.data.remote.ApiService
import org.json.JSONObject

class PelangganRepository(private val apiService: ApiService) {

    private fun parseError(errorBody: String?, fallback: String): String {
        return try {
            if (errorBody.isNullOrBlank()) fallback
            else JSONObject(errorBody).optString("message", fallback)
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun getAll(search: String? = null): Result<List<Pelanggan>> = try {
        val response = apiService.getPelanggan(search?.takeIf { it.isNotBlank() })
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.data ?: emptyList())
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat pelanggan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun getById(id: Int): Result<Pelanggan> = try {
        val response = apiService.getPelangganById(id)
        val item = response.body()?.data
        if (response.isSuccessful && response.body()?.success == true && item != null) {
            Result.success(item)
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Pelanggan tidak ditemukan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun create(
        nama: String,
        noHp: String,
        email: String,
        alamat: String
    ): Result<String> = try {
        val response = apiService.createPelanggan(
            PelangganRequest(
                nama = nama,
                noHp = noHp,
                email = email.takeIf { it.isNotBlank() },
                alamat = alamat.takeIf { it.isNotBlank() }
            )
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Pelanggan berhasil ditambahkan")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menambahkan pelanggan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun update(
        id: Int,
        nama: String,
        noHp: String,
        email: String,
        alamat: String
    ): Result<String> = try {
        val response = apiService.updatePelanggan(
            id,
            PelangganRequest(
                nama = nama,
                noHp = noHp,
                email = email.takeIf { it.isNotBlank() },
                alamat = alamat.takeIf { it.isNotBlank() }
            )
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Pelanggan berhasil diperbarui")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui pelanggan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun delete(id: Int): Result<String> = try {
        val response = apiService.deletePelanggan(id)
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Pelanggan berhasil dihapus")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus pelanggan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }
}
