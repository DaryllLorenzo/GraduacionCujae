package com.miapp.data.api

import com.miapp.data.model.ApiResponse
import com.miapp.data.model.VerifyQrRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("verify_qr")
    suspend fun verifyQr(@Body request: VerifyQrRequest): Response<ApiResponse>
}
