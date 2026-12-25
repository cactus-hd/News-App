package com.amir.lrpr.model

data class AuthRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val createdAt: String,
    val lastLoginAt: String? = null
)

data class AuthResponse(
    val message: String,
    val accessToken: String,
    val tokenType: String,
    val expiresIn: Int,
    val user: UserDto
)

data class MeResponse(val user: UserDto)

data class ApiError(
    val error: String,
    val message: String
)