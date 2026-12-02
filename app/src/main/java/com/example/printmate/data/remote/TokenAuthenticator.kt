package com.example.printmate.data.remote

import com.example.printmate.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val refreshApiService: AuthApiService
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/login") || path.endsWith("/register") || path.endsWith("/refresh")) {
            return null
        }

        // Cegah pengulangan tanpa batas jika token tetap ditolak
        if (responseCount(response) >= 2) {
            sessionManager.clearSession()
            return null
        }

        val refreshToken = sessionManager.getRefreshToken() ?: run {
            sessionManager.clearSession()
            return null
        }

        val newAccessToken = runBlocking {
            try {
                val res = refreshApiService.refresh(RefreshRequest(refreshToken))
                if (res.isSuccessful && res.body()?.status == true) {
                    res.body()?.data?.accessToken
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }

        return if (!newAccessToken.isNullOrEmpty()) {
            sessionManager.saveAccessToken(newAccessToken)
            response.request.newBuilder()
                .header("Authorization", "Bearer $newAccessToken")
                .build()
        } else {
            sessionManager.clearSession()
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}