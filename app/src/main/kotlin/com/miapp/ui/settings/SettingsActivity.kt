package com.miapp.ui.settings

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.miapp.R
import com.miapp.data.database.DatabaseHelper
import com.miapp.data.database.DatabaseInitializer
import com.miapp.data.model.AppMode
import com.miapp.data.repository.UserRepository

class SettingsActivity : AppCompatActivity() {

    private lateinit var userRepository: UserRepository

    // Modo
    private lateinit var radioLocal: RadioButton
    private lateinit var radioServer: RadioButton
    private lateinit var tvModeDescription: TextView

    // Seeders
    private lateinit var tvUserCount: TextView
    private lateinit var btnResetSeeders: Button

    // Credenciales servidor
    private lateinit var serverCredentialsSection: LinearLayout
    private lateinit var etHost: EditText
    private lateinit var etPort: EditText
    private lateinit var etDatabase: EditText
    private lateinit var etUser: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSaveCredentials: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        userRepository = UserRepository(this)

        bindViews()
        loadCurrentState()
        setupListeners()
    }

    private fun bindViews() {
        radioLocal = findViewById(R.id.radioLocal)
        radioServer = findViewById(R.id.radioServer)
        tvModeDescription = findViewById(R.id.tvModeDescription)

        tvUserCount = findViewById(R.id.tvUserCount)
        btnResetSeeders = findViewById(R.id.btnResetSeeders)

        serverCredentialsSection = findViewById(R.id.serverCredentialsSection)
        etHost = findViewById(R.id.etHost)
        etPort = findViewById(R.id.etPort)
        etDatabase = findViewById(R.id.etDatabase)
        etUser = findViewById(R.id.etUser)
        etPassword = findViewById(R.id.etPassword)
        btnSaveCredentials = findViewById(R.id.btnSaveCredentials)
    }

    private fun loadCurrentState() {
        // Modo activo
        val currentMode = userRepository.getAppMode()
        when (currentMode) {
            AppMode.LOCAL -> {
                radioLocal.isChecked = true
                showModeDescription(AppMode.LOCAL)
                setServerCredentialsVisible(false)
            }
            AppMode.SERVER -> {
                radioServer.isChecked = true
                showModeDescription(AppMode.SERVER)
                setServerCredentialsVisible(true)
            }
        }

        // Conteo de usuarios
        updateUserCount()

        // Credenciales guardadas
        etHost.setText(userRepository.getConfigValue(DatabaseHelper.KEY_SERVER_HOST) ?: "")
        etPort.setText(userRepository.getConfigValue(DatabaseHelper.KEY_SERVER_PORT) ?: "")
        etDatabase.setText(userRepository.getConfigValue(DatabaseHelper.KEY_SERVER_DB) ?: "")
        etUser.setText(userRepository.getConfigValue(DatabaseHelper.KEY_SERVER_USER) ?: "")
        etPassword.setText(userRepository.getConfigValue(DatabaseHelper.KEY_SERVER_PASSWORD) ?: "")
    }

    private fun setupListeners() {
        radioLocal.setOnClickListener {
            userRepository.setAppMode(AppMode.LOCAL)
            showModeDescription(AppMode.LOCAL)
            setServerCredentialsVisible(false)
        }

        radioServer.setOnClickListener {
            userRepository.setAppMode(AppMode.SERVER)
            showModeDescription(AppMode.SERVER)
            setServerCredentialsVisible(true)
        }

        btnResetSeeders.setOnClickListener {
            confirmResetSeeders()
        }

        btnSaveCredentials.setOnClickListener {
            saveCredentials()
        }
    }

    private fun showModeDescription(mode: AppMode) {
        tvModeDescription.text = mode.description
    }

    private fun setServerCredentialsVisible(visible: Boolean) {
        serverCredentialsSection.visibility = if (visible) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun updateUserCount() {
        val count = userRepository.getUserCount()
        tvUserCount.text = "Invitados en base de datos local: $count"
    }

    private fun confirmResetSeeders() {
        AlertDialog.Builder(this)
            .setTitle("Reiniciar Seeders")
            .setMessage("¿Borrar todos los usuarios y restaurar el set original? Esta acción no se puede deshacer.")
            .setPositiveButton("Reiniciar") { _, _ ->
                DatabaseInitializer.resetAndSeed(this)
                updateUserCount()
                Toast.makeText(this, "Seeders reiniciados correctamente", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun saveCredentials() {
        val host = etHost.text.toString().trim()
        val port = etPort.text.toString().trim()
        val db = etDatabase.text.toString().trim()
        val user = etUser.text.toString().trim()
        val password = etPassword.text.toString()

        if (host.isEmpty() || port.isEmpty() || db.isEmpty() || user.isEmpty()) {
            Toast.makeText(this, "Host, puerto, base de datos y usuario son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        userRepository.setConfigValue(DatabaseHelper.KEY_SERVER_HOST, host)
        userRepository.setConfigValue(DatabaseHelper.KEY_SERVER_PORT, port)
        userRepository.setConfigValue(DatabaseHelper.KEY_SERVER_DB, db)
        userRepository.setConfigValue(DatabaseHelper.KEY_SERVER_USER, user)
        userRepository.setConfigValue(DatabaseHelper.KEY_SERVER_PASSWORD, password)

        Toast.makeText(this, "Credenciales guardadas", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        userRepository.close()
    }
}
