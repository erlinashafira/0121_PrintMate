package com.example.printmate.data.repository

import com.example.printmate.data.local.SessionManager
import com.example.printmate.data.remote.AuthApiService
import com.example.printmate.data.remote.LoginRequest
import com.example.printmate.data.remote.RegisterRequest
import org.json.JSONObject

class AuthRepository(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager
) {
    private fun parseError(errorBody: String?, fallback: String): String {
        return try {
            if (errorBody.isNullOrBlank()) fallback
            else JSONObject(errorBody).optString("message", fallback)
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun register(nama: String, email: String, password: String): Result<String> = try {
        val response = authApiService.register(
            RegisterRequest(nama = nama, email = email, password = password)
        )
        if (response.isSuccessful && response.body()?.success == true) {
            Result.success(response.body()?.message ?: "Registrasi berhasil. Silakan login.")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Registrasi gagal")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun login(email: String, password: String): Result<String> = try {
        val response = authApiService.login(LoginRequest(email = email, password = password))
        val body = response.body()
        if (response.isSuccessful && body?.success == true && body.data != null) {
            sessionManager.saveSession(
                accessToken = body.data.accessToken,
                refreshToken = body.data.refreshToken,
                userName = body.data.user.nama
            )
            Result.success(body.message ?: "Login berhasil")
        } else {
            Result.failure(Exception(parseError(response.errorBody()?.string(), "Email atau kata sandi salah")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
    }

    suspend fun logout(): Result<String> {
        return try {
            authApiService.logout()
            Result.success("Logout berhasil")
        } catch (_: Exception) {
            Result.success("Sesi lokal dihapus")
        } finally {
            sessionManager.clearSession()
        }
    }
}
