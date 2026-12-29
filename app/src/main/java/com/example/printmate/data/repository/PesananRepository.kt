package com.example.printmate.data.repository

import com.example.printmate.data.model.CreatePesananRequest
import com.example.printmate.data.model.Pesanan
import com.example.printmate.data.model.PesananItemRequest
import com.example.printmate.data.model.UpdatePesananRequest
import com.example.printmate.data.remote.ApiService
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class PesananRepository(private val apiService: ApiService) {

    suspend fun getAll(
        search: String = "",
        status: String = "Semua"
    ): Result<List<Pesanan>> {
        return try {
            val response = apiService.getPesanan(
                search = search.trim().takeIf { it.isNotEmpty() },
                status = status.trim().takeIf { it.isNotEmpty() && it != "Semua" }
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.data ?: emptyList())
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: parseError(response, "Gagal memuat data pesanan")
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat memuat pesanan"))
        }
    }

    suspend fun getById(id: Int): Result<Pesanan> {
        return try {
            val response = apiService.getPesananById(id)
            val body = response.body()
            val item = body?.data
            if (response.isSuccessful && body?.success == true && item != null) {
                Result.success(item)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: parseError(response, "Gagal memuat detail pesanan")
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat memuat detail pesanan"))
        }
    }

    suspend fun create(
        idPelanggan: Int,
        tanggalTarget: String,
        catatan: String,
        items: List<PesananItemRequest>
    ): Result<String> {
        return try {
            val request = CreatePesananRequest(
                idPelanggan = idPelanggan,
                tanggalTarget = tanggalTarget,
                catatan = catatan.ifBlank { null },
                items = items
            )
            val response = apiService.createPesanan(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message ?: "Pesanan berhasil disimpan")
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: parseError(response, "Gagal menyimpan pesanan")
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat menyimpan pesanan"))
        }
    }

    suspend fun update(
        idPesanan: Int,
        tanggalTarget: String,
        status: String,
        catatan: String
    ): Result<String> {
        return try {
            val request = UpdatePesananRequest(
                tanggalTarget = tanggalTarget,
                status = status,
                catatan = catatan.ifBlank { null }
            )
            val response = apiService.updatePesanan(idPesanan, request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message ?: "Pesanan berhasil diperbarui")
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: parseError(response, "Gagal memperbarui pesanan")
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat memperbarui pesanan"))
        }
    }

    suspend fun delete(idPesanan: Int): Result<String> {
        return try {
            val response = apiService.deletePesanan(idPesanan)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message ?: "Pesanan berhasil dihapus")
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: parseError(response, "Gagal menghapus pesanan")
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat menghapus pesanan"))
        }
    }

    private fun parseError(response: Response<*>, fallback: String): String {
        return try {
            val raw = response.errorBody()?.string()
            if (!raw.isNullOrBlank()) {
                val msg = JSONObject(raw).optString("message")
                if (msg.isNotBlank()) msg else fallback
            } else {
                fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}
