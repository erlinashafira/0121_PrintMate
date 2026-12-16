package com.example.printmate.data.remote

import com.example.printmate.data.model.BasicResponse
import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class LoginResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: LoginData? = null
)

data class LoginData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

data class UserDto(
    @SerializedName("id_user") val idUser: Int,
    val nama: String,
    val email: String
)

data class RefreshResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: RefreshData? = null
)

data class RefreshData(
    val accessToken: String
)
