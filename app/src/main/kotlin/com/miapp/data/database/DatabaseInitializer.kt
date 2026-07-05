package com.miapp.data.database

import android.content.Context
import com.miapp.data.repository.UserRepository

object DatabaseInitializer {
    fun initializeDatabase(context: Context) {
        val userRepository = UserRepository(context)
        
        // Only initialize if database is empty
        if (userRepository.getUserCount() == 0) {
            // Insert test users
            userRepository.insertUser("Pepe", "pepe@x.com")
            userRepository.insertUser("María", "maria@empresa.com")
        }
        
        userRepository.close()
    }
}
