package com.example.printmate.data.remote

import com.example.printmate.data.model.ApiResponse
import com.example.printmate.data.model.BahanBaku
import com.example.printmate.data.model.BahanBakuRequest
import com.example.printmate.data.model.CreatePesananRequest
import com.example.printmate.data.model.Kategori
import com.example.printmate.data.model.KategoriRequest
import com.example.printmate.data.model.Pelanggan
import com.example.printmate.data.model.PelangganRequest
import com.example.printmate.data.model.Pesanan
import com.example.printmate.data.model.Produk
import com.example.printmate.data.model.ProdukRequest
import com.example.printmate.data.model.UpdatePesananRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // --- KATEGORI ---
    @GET("api/kategori")
    suspend fun getKategori(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Kategori>>>

    @GET("api/kategori/{id}")
    suspend fun getKategoriById(
        @Path("id") id: Int
    ): Response<ApiResponse<Kategori>>

    @POST("api/kategori")
    suspend fun createKategori(
        @Body request: KategoriRequest
    ): Response<ApiResponse<Kategori>>

    @PUT("api/kategori/{id}")
    suspend fun updateKategori(
        @Path("id") id: Int,
        @Body request: KategoriRequest
    ): Response<ApiResponse<Kategori>>

    @DELETE("api/kategori/{id}")
    suspend fun deleteKategori(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>

    // --- BAHAN BAKU ---
    @GET("api/bahan-baku")
    suspend fun getBahanBaku(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<BahanBaku>>>

    @GET("api/bahan-baku/{id}")
    suspend fun getBahanBakuById(
        @Path("id") id: Int
    ): Response<ApiResponse<BahanBaku>>

    @POST("api/bahan-baku")
    suspend fun createBahanBaku(
        @Body request: BahanBakuRequest
    ): Response<ApiResponse<BahanBaku>>

    @PUT("api/bahan-baku/{id}")
    suspend fun updateBahanBaku(
        @Path("id") id: Int,
        @Body request: BahanBakuRequest
    ): Response<ApiResponse<BahanBaku>>

    @DELETE("api/bahan-baku/{id}")
    suspend fun deleteBahanBaku(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>

    // --- PRODUK ---
    @GET("api/produk")
    suspend fun getProduk(
        @Query("search") search: String? = null,
        @Query("id_kategori") idKategori: Int? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<Produk>>>

    @GET("api/produk/{id}")
    suspend fun getProdukById(
        @Path("id") id: Int
    ): Response<ApiResponse<Produk>>

    @POST("api/produk")
    suspend fun createProduk(
        @Body request: ProdukRequest
    ): Response<ApiResponse<Produk>>

    @PUT("api/produk/{id}")
    suspend fun updateProduk(
        @Path("id") id: Int,
        @Body request: ProdukRequest
    ): Response<ApiResponse<Produk>>

    @DELETE("api/produk/{id}")
    suspend fun deleteProduk(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>

    // --- PELANGGAN ---
    @GET("api/pelanggan")
    suspend fun getPelanggan(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Pelanggan>>>

    @GET("api/pelanggan/{id}")
    suspend fun getPelangganById(
        @Path("id") id: Int
    ): Response<ApiResponse<Pelanggan>>

    @POST("api/pelanggan")
    suspend fun createPelanggan(
        @Body request: PelangganRequest
    ): Response<ApiResponse<Pelanggan>>

    @PUT("api/pelanggan/{id}")
    suspend fun updatePelanggan(
        @Path("id") id: Int,
        @Body request: PelangganRequest
    ): Response<ApiResponse<Pelanggan>>

    @DELETE("api/pelanggan/{id}")
    suspend fun deletePelanggan(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>

    // --- PESANAN ---
    @GET("api/pesanan")
    suspend fun getPesanan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<Pesanan>>>

    @GET("api/pesanan/{id}")
    suspend fun getPesananById(
        @Path("id") id: Int
    ): Response<ApiResponse<Pesanan>>

    @POST("api/pesanan")
    suspend fun createPesanan(
        @Body request: CreatePesananRequest
    ): Response<ApiResponse<Pesanan>>

    @PUT("api/pesanan/{id}")
    suspend fun updatePesanan(
        @Path("id") id: Int,
        @Body request: UpdatePesananRequest
    ): Response<ApiResponse<Pesanan>>

    @DELETE("api/pesanan/{id}")
    suspend fun deletePesanan(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>
}
