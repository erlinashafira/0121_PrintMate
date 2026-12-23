package com.example.printmate.data.repository

import com.example.printmate.data.model.Pesanan
import com.example.printmate.data.model.PesananCreateRequest
import com.example.printmate.data.model.PesananItemRequest
import com.example.printmate.data.model.PesananStatusRequest
import com.example.printmate.data.remote.ApiService
import org.json.JSONObject

class PesananRepository(private val apiService: ApiService) {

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
        status: String? = null
    ): Result<List<Pesanan>> = try {
        val response = apiService.getPesanan(
            search = search?.takeIf { it.isNotBlank() },
            status = status?.takeIf { it.isNotBlank() && it != "Semua" }
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.data ?: emptyList())
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat pesanan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun getById(id: Int): Result<Pesanan> = try {
        val response = apiService.getPesananById(id)
        val item = response.body()?.data
        if (response.isSuccessful && response.body()?.success == true && item != null) {
            Result.success(item)
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Pesanan tidak ditemukan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun create(
        idPelanggan: Int,
        catatan: String,
        desainUri: String?,
        items: List<PesananItemRequest>
    ): Result<String> = try {
        val response = apiService.createPesanan(
            PesananCreateRequest(
                idPelanggan = idPelanggan,
                catatan = catatan.takeIf { it.isNotBlank() },
                desainUri = desainUri?.takeIf { it.isNotBlank() },
                items = items
            )
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Pesanan berhasil dibuat")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal membuat pesanan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun updateStatus(id: Int, status: String): Result<String> = try {
        val response = apiService.updateStatusPesanan(id, PesananStatusRequest(status))
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Status pesanan berhasil diperbarui")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui status")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun delete(id: Int): Result<String> = try {
        val response = apiService.deletePesanan(id)
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Pesanan berhasil dihapus")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus pesanan")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }
}
