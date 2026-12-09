package com.example.printmate.data.remote

import com.example.printmate.data.model.BasicResponse
import com.example.printmate.data.model.KategoriListResponse
import com.example.printmate.data.model.KategoriRequest
import com.example.printmate.data.model.KategoriSingleResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- KATEGORI ---
    @GET("api/kategori")
    suspend fun getKategori(
        @Query("search") search: String? = null
    ): Response<KategoriListResponse>

    @GET("api/kategori/{id}")
    suspend fun getKategoriById(
        @Path("id") id: Int
    ): Response<KategoriSingleResponse>

    @POST("api/kategori")
    suspend fun createKategori(
        @Body request: KategoriRequest
    ): Response<KategoriSingleResponse>

    @PUT("api/kategori/{id}")
    suspend fun updateKategori(
        @Path("id") id: Int,
        @Body request: KategoriRequest
    ): Response<KategoriSingleResponse>

    @DELETE("api/kategori/{id}")
    suspend fun deleteKategori(
        @Path("id") id: Int
    ): Response<BasicResponse>
}