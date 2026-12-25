package com.amir.lrpr.utils

import android.util.Log
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

object ApiRepository {


    suspend fun <T> safeApiCall(request: suspend () ->T): Result<T> {
        return try {
            val Response = request()
            Result.success(Response)
        } catch (e: Exception) {
            when (e) {
                is IOException -> Log.e("TAG", "connection error")
                is HttpException -> Log.e("TAG", "Http error")
                else -> Log.e("TAG", "Unknown error")
            }
            Result.failure(e)
        }
    }


}