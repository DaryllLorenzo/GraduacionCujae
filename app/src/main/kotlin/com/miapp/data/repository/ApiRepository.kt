package com.miapp.data.repository

import com.miapp.data.api.ApiService
import com.miapp.data.database.DatabaseHelper
import com.miapp.data.model.ApiResponse
import com.miapp.data.model.User
import com.miapp.data.model.VerifyQrRequest
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Repositorio que verifica invitaciones contra la API REST.
 * La conexión se establece con las credenciales guardadas en la tabla app_config.
 */
class ApiRepository(
    private val host: String,
    private val port: String
) {

    private val apiService: ApiService by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        val baseUrl = "http://$host:$port/"

        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    /**
     * Resultado de una operación contra la API.
     */
    sealed class ApiResult {
        data class Success(val user: User) : ApiResult()
        object NotFound : ApiResult()
        data class Error(val message: String) : ApiResult()
    }

    /**
     * Verifica la invitación en la API:
     * envía id y code, y si es válido, la API elimina el registro.
     */
    suspend fun verifyAndConsume(id: Int, code: String): ApiResult {
        return try {
            val request = VerifyQrRequest(id, code)
            val response = apiService.verifyQr(request)

            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.success && apiResponse.user != null) {
                    ApiResult.Success(apiResponse.user)
                } else {
                    ApiResult.NotFound
                }
            } else if (response.code() == 404) {
                ApiResult.NotFound
            } else {
                ApiResult.Error("Error HTTP: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResult.Error("Error de conexión: ${e.message}")
        }
    }

    companion object {
        /**
         * Crea un ApiRepository a partir de los valores guardados en la BD local.
         */
        fun fromConfig(dbHelper: DatabaseHelper): ApiRepository {
            return ApiRepository(
                host = dbHelper.getConfigValue(DatabaseHelper.KEY_API_HOST) ?: "192.168.1.100",
                port = dbHelper.getConfigValue(DatabaseHelper.KEY_API_PORT) ?: "3000"
            )
        }
    }
}
