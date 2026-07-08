package com.miapp.data.repository

import android.content.Context
import com.miapp.data.database.DatabaseHelper
import com.miapp.data.model.AppMode
import com.miapp.data.model.User

class UserRepository(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun insertUser(consecutivo: Int, uuid: String): Long {
        return dbHelper.insertUser(consecutivo, uuid)
    }

    /**
     * Verifica la invitación buscando por consecutivo y uuid simultáneamente.
     * Devuelve el usuario si ambos coinciden y está activo, null en caso contrario.
     */
    fun findUserByConsecutivoAndUuid(consecutivo: Int, uuid: String): User? {
        return dbHelper.findUserByConsecutivoAndUuid(consecutivo, uuid)
    }

    fun deleteUser(user: User): Int {
        return dbHelper.deleteUser(user)
    }

    fun getAllUsers(): List<User> {
        return dbHelper.getAllUsers()
    }

    fun resetUsers() {
        dbHelper.resetUsers()
    }

    fun getUserCount(): Int {
        return dbHelper.getUserCount()
    }

    // ── Configuración ─────────────────────────────────────────────────────────

    fun getAppMode(): AppMode = dbHelper.getAppMode()

    fun setAppMode(mode: AppMode) = dbHelper.setAppMode(mode)

    fun getConfigValue(key: String): String? = dbHelper.getConfigValue(key)

    fun setConfigValue(key: String, value: String) = dbHelper.setConfigValue(key, value)

    fun close() {
        dbHelper.close()
    }
}
