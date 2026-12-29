package com.example.printmate.data.remote

import com.example.printmate.data.local.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:3000/"

    @Volatile
    private var authorizedRetrofit: Retrofit? = null
    @Volatile
    private var cachedSessionManager: SessionManager? = null

    private fun getAuthorizedRetrofit(sessionManager: SessionManager): Retrofit {
        val existing = authorizedRetrofit
        if (existing != null && cachedSessionManager === sessionManager) {
            return existing
        }

        return synchronized(this) {
            val recheck = authorizedRetrofit
            if (recheck != null && cachedSessionManager === sessionManager) {
                return recheck
            }

            val baseRetrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            val refreshOnlyService = baseRetrofit.create(AuthApiService::class.java)

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(sessionManager))
                .authenticator(TokenAuthenticator(sessionManager, refreshOnlyService))
                .build()

            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .also {
                    cachedSessionManager = sessionManager
                    authorizedRetrofit = it
                }
        }
    }

    fun createAuthService(sessionManager: SessionManager): AuthApiService {
        return getAuthorizedRetrofit(sessionManager).create(AuthApiService::class.java)
    }

    fun createApiService(sessionManager: SessionManager): ApiService {
        return getAuthorizedRetrofit(sessionManager).create(ApiService::class.java)
    }
}
