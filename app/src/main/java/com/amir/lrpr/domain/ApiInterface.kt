package com.amir.lrpr.domain

import com.amir.lrpr.model.AuthRequest
import com.amir.lrpr.model.AuthResponse
import com.amir.lrpr.model.MeResponse
import com.amir.lrpr.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiInterface {
    @POST("api/v1/auth/register")
    suspend fun register(
        @Body body: RegisterRequest
    ): Response<AuthResponse>

    @POST("api/v1/auth/login")
    suspend fun login(
        @Body body: AuthRequest
    ): Response<AuthResponse>

    @GET("api/v1/auth/me")
    suspend fun me(
        @Header("Authorization") token: String
    ): Response<MeResponse>

    @POST("api/v1/auth/logout")
    suspend fun logout(
        @Header("Authorization") token: String
    ): Response<Map<String, String>>
}