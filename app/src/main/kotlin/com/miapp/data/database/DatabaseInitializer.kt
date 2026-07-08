package com.miapp.data.database

import android.content.Context
import com.miapp.data.UserData
import com.miapp.data.repository.UserRepository

object DatabaseInitializer {

    /**
     * Inicializa la BD solo si la tabla de usuarios está vacía (primer arranque).
     */
    fun initializeDatabase(context: Context) {
        val repo = UserRepository(context)
        if (repo.getUserCount() == 0) {
            seedUsers(repo)
        }
        repo.close()
    }

    /**
     * Borra todos los usuarios y los vuelve a insertar desde UserData.
     * Llamado desde el botón "Reiniciar Seeders" en ajustes.
     */
    fun resetAndSeed(context: Context) {
        val repo = UserRepository(context)
        repo.resetUsers()
        seedUsers(repo)
        repo.close()
    }

    private fun seedUsers(repo: UserRepository) {
        UserData.USERS.forEach { seed ->
            repo.insertUser(seed.consecutivo, seed.uuid)
        }
    }
}
