package com.miapp.data.database

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.miapp.data.repository.UserRepository

object DatabaseInitializer {

    private const val TAG = "DatabaseInitializer"
    private const val SEEDER_FILE = "seeder.json"

    // Refleja exactamente la estructura del JSON
    private data class UserSeed(
        @SerializedName("id") val id: Int,
        @SerializedName("code") val code: String
    )

    /**
     * Inicializa la BD solo si la tabla de usuarios está vacía (primer arranque).
     */
    fun initializeDatabase(context: Context) {
        val repo = UserRepository(context)
        if (repo.getUserCount() == 0) {
            seedUsers(context, repo)
        }
        repo.close()
    }

    /**
     * Borra todos los usuarios y los vuelve a insertar desde seeder.json.
     * Llamado desde el botón "Reiniciar Seeders" en ajustes.
     */
    fun resetAndSeed(context: Context) {
        val repo = UserRepository(context)
        repo.resetUsers()
        seedUsers(context, repo)
        repo.close()
    }

    private fun seedUsers(context: Context, repo: UserRepository) {
        val seeds = loadSeeds(context)
        if (seeds.isEmpty()) {
            Log.e(TAG, "No se encontraron entradas en $SEEDER_FILE")
            return
        }
        seeds.forEach { seed ->
            repo.insertUser(seed.id, seed.code)
        }
        Log.d(TAG, "Insertadas ${seeds.size} entradas desde $SEEDER_FILE")
    }

    private fun loadSeeds(context: Context): List<UserSeed> {
        return try {
            val json = context.assets.open(SEEDER_FILE).bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<UserSeed>>() {}.type
            Gson().fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error al leer $SEEDER_FILE: ${e.message}")
            emptyList()
        }
    }
}
