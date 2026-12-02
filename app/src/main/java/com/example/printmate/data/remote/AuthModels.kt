package com.example.printmate.data.remote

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

data class BasicResponse(
    val status: Boolean,
    val message: String
)

data class LoginResponse(
    val status: Boolean,
    val message: String,
    val data: LoginData?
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
    val status: Boolean,
    val message: String,
    val data: RefreshData?
)

data class RefreshData(
    val accessToken: String
)