package com.miapp.data.model

data class ApiResponse(
    val success: Boolean,
    val message: String? = null,
    val user: User? = null
)

data class VerifyQrRequest(
    val id: Int,
    val code: String
)
