package com.example.printmate.data.remote

import com.example.printmate.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- KATEGORI ---
    @GET("api/kategori")
    suspend fun getKategori(@Query("search") search: String? = null): Response<KategoriListResponse>

    @GET("api/kategori/{id}")
    suspend fun getKategoriById(@Path("id") id: Int): Response<KategoriSingleResponse>

    @POST("api/kategori")
    suspend fun createKategori(@Body request: KategoriRequest): Response<KategoriSingleResponse>

    @PUT("api/kategori/{id}")
    suspend fun updateKategori(@Path("id") id: Int, @Body request: KategoriRequest): Response<KategoriSingleResponse>

    @DELETE("api/kategori/{id}")
    suspend fun deleteKategori(@Path("id") id: Int): Response<BasicResponse>

    // --- BAHAN BAKU ---
    @GET("api/bahan-baku")
    suspend fun getBahanBaku(@Query("search") search: String? = null): Response<BahanBakuListResponse>

    @GET("api/bahan-baku/{id}")
    suspend fun getBahanBakuById(@Path("id") id: Int): Response<BahanBakuSingleResponse>

    @POST("api/bahan-baku")
    suspend fun createBahanBaku(@Body request: BahanBakuRequest): Response<BahanBakuSingleResponse>

    @PUT("api/bahan-baku/{id}")
    suspend fun updateBahanBaku(@Path("id") id: Int, @Body request: BahanBakuRequest): Response<BahanBakuSingleResponse>

    @DELETE("api/bahan-baku/{id}")
    suspend fun deleteBahanBaku(@Path("id") id: Int): Response<BasicResponse>

    // --- PRODUK ---
    @GET("api/produk")
    suspend fun getProduk(
        @Query("search") search: String? = null,
        @Query("id_kategori") idKategori: Int? = null,
        @Query("status") status: String? = null
    ): Response<ProdukListResponse>

    @GET("api/produk/{id}")
    suspend fun getProdukById(@Path("id") id: Int): Response<ProdukSingleResponse>

    @POST("api/produk")
    suspend fun createProduk(@Body request: ProdukRequest): Response<ProdukSingleResponse>

    @PUT("api/produk/{id}")
    suspend fun updateProduk(@Path("id") id: Int, @Body request: ProdukRequest): Response<ProdukSingleResponse>

    @DELETE("api/produk/{id}")
    suspend fun deleteProduk(@Path("id") id: Int): Response<BasicResponse>

    // --- PESANAN ---
    @GET("api/pesanan")
    suspend fun getPesanan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<PesananListResponse>

    @GET("api/pesanan/{id}")
    suspend fun getPesananById(@Path("id") id: Int): Response<PesananSingleResponse>

    @POST("api/pesanan")
    suspend fun createPesanan(@Body request: PesananCreateRequest): Response<PesananSingleResponse>

    @PUT("api/pesanan/{id}/status")
    suspend fun updateStatusPesanan(
        @Path("id") id: Int,
        @Body request: PesananStatusRequest
    ): Response<PesananSingleResponse>

    @DELETE("api/pesanan/{id}")
    suspend fun deletePesanan(@Path("id") id: Int): Response<BasicResponse>

    // --- PELANGGAN ---
    @GET("api/pelanggan")
    suspend fun getPelanggan(@Query("search") search: String? = null): Response<PelangganListResponse>

    @GET("api/pelanggan/{id}")
    suspend fun getPelangganById(@Path("id") id: Int): Response<PelangganSingleResponse>

    @POST("api/pelanggan")
    suspend fun createPelanggan(@Body request: PelangganRequest): Response<PelangganSingleResponse>

    @PUT("api/pelanggan/{id}")
    suspend fun updatePelanggan(
        @Path("id") id: Int,
        @Body request: PelangganRequest
    ): Response<PelangganSingleResponse>

    @DELETE("api/pelanggan/{id}")
    suspend fun deletePelanggan(@Path("id") id: Int): Response<BasicResponse>

}
