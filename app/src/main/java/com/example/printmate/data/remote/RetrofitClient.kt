package com.example.printmate.data.remote

import com.example.printmate.data.local.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:3000/"

    private fun buildAuthorizedRetrofit(sessionManager: SessionManager): Retrofit {
        val baseRetrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val refreshOnlyService = baseRetrofit.create(AuthApiService::class.java)

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .authenticator(TokenAuthenticator(sessionManager, refreshOnlyService))
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun createAuthService(sessionManager: SessionManager): AuthApiService {
        return buildAuthorizedRetrofit(sessionManager).create(AuthApiService::class.java)
    }

    fun createApiService(sessionManager: SessionManager): ApiService {
        return buildAuthorizedRetrofit(sessionManager).create(ApiService::class.java)
    }
}
