package com.miapp.data.repository

import android.content.Context
import com.miapp.data.database.DatabaseHelper
import com.miapp.data.model.User

class UserRepository(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun insertUser(name: String, email: String): Long {
        return dbHelper.insertUser(name, email)
    }

    fun findUserByEmail(email: String): User? {
        return dbHelper.findUserByEmail(email)
    }

    fun deleteUser(user: User): Int {
        return dbHelper.deleteUser(user)
    }

    fun getAllUsers(): List<User> {
        return dbHelper.getAllUsers()
    }

    fun resetDatabase() {
        dbHelper.resetDatabase()
    }

    fun getUserCount(): Int {
        return dbHelper.getUserCount()
    }

    fun close() {
        dbHelper.close()
    }
}
