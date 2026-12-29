package com.example.printmate.data.repository

import com.example.printmate.data.model.Pelanggan
import com.example.printmate.data.model.PelangganRequest
import com.example.printmate.data.remote.ApiService
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class PelangganRepository(private val apiService: ApiService) {

    suspend fun getAll(search: String = ""): Result<List<Pelanggan>> {
        return try {
            val response = apiService.getPelanggan(
                search = search.trim().takeIf { it.isNotEmpty() }
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.data ?: emptyList())
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: parseError(response, "Gagal memuat data pelanggan")
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat memuat pelanggan"))
        }
    }

    suspend fun getById(id: Int): Result<Pelanggan> {
        return try {
            val response = apiService.getPelangganById(id)
            val body = response.body()
            val item = body?.data
            if (response.isSuccessful && body?.success == true && item != null) {
                Result.success(item)
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: parseError(response, "Gagal memuat detail pelanggan")
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat memuat detail pelanggan"))
        }
    }

    suspend fun create(
        nama: String,
        noHp: String,
        alamat: String
    ): Result<String> {
        return try {
            val request = PelangganRequest(
                nama = nama,
                noHp = noHp,
                alamat = alamat.ifBlank { null }
            )
            val response = apiService.createPelanggan(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message ?: "Pelanggan berhasil ditambahkan")
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: parseError(response, "Gagal menambahkan pelanggan")
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat menambah pelanggan"))
        }
    }

    suspend fun update(
        id: Int,
        nama: String,
        noHp: String,
        alamat: String
    ): Result<String> {
        return try {
            val request = PelangganRequest(
                nama = nama,
                noHp = noHp,
                alamat = alamat.ifBlank { null }
            )
            val response = apiService.updatePelanggan(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message ?: "Pelanggan berhasil diperbarui")
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: parseError(response, "Gagal memperbarui pelanggan")
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat memperbarui pelanggan"))
        }
    }

    suspend fun delete(id: Int): Result<String> {
        return try {
            val response = apiService.deletePelanggan(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message ?: "Pelanggan berhasil dihapus")
            } else {
                Result.failure(
                    Exception(
                        body?.message ?: parseError(response, "Gagal menghapus pelanggan")
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat menghapus pelanggan"))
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
