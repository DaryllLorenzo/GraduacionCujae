package com.miapp.ui.settings

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.miapp.R
import com.miapp.data.database.DatabaseInitializer
import com.miapp.data.repository.UserRepository

class SettingsActivity : AppCompatActivity() {

    private lateinit var userRepository: UserRepository
    private lateinit var tvUserCount: TextView
    private lateinit var btnResetDatabase: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        userRepository = UserRepository(this)
        tvUserCount = findViewById(R.id.tvUserCount)
        btnResetDatabase = findViewById(R.id.btnResetDatabase)

        updateUserCount()

        btnResetDatabase.setOnClickListener {
            resetDatabase()
        }
    }

    private fun updateUserCount() {
        val count = userRepository.getUserCount()
        tvUserCount.text = "Usuarios en base de datos: $count"
    }

    private fun resetDatabase() {
        userRepository.resetDatabase()
        DatabaseInitializer.initializeDatabase(this)
        updateUserCount()
        Toast.makeText(this, "Base de datos reiniciada correctamente", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        userRepository.close()
    }
}
