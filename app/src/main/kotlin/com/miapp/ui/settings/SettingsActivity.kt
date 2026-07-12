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

    // Configuración API
    private lateinit var serverCredentialsSection: LinearLayout
    private lateinit var etHost: EditText
    private lateinit var etPort: EditText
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

        // Configuración API guardada
        etHost.setText(userRepository.getConfigValue(DatabaseHelper.KEY_API_HOST) ?: "")
        etPort.setText(userRepository.getConfigValue(DatabaseHelper.KEY_API_PORT) ?: "")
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
            saveApiConfig()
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

    private fun saveApiConfig() {
        val host = etHost.text.toString().trim()
        val port = etPort.text.toString().trim()

        if (host.isEmpty() || port.isEmpty()) {
            Toast.makeText(this, "Host y puerto son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        userRepository.setConfigValue(DatabaseHelper.KEY_API_HOST, host)
        userRepository.setConfigValue(DatabaseHelper.KEY_API_PORT, port)

        Toast.makeText(this, "Configuración API guardada", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        userRepository.close()
    }
}
