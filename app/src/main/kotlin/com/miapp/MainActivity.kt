package com.miapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.miapp.data.database.DatabaseHelper
import com.miapp.data.database.DatabaseInitializer
import com.miapp.data.model.AppMode
import com.miapp.data.repository.ApiRepository
import com.miapp.data.repository.UserRepository
import com.miapp.ui.settings.SettingsActivity
import com.miapp.util.QrParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var barcodeView: DecoratedBarcodeView
    private lateinit var tvScannedText: TextView
    private lateinit var tvCurrentMode: TextView
    private lateinit var fabSettings: FloatingActionButton
    private lateinit var userRepository: UserRepository

    private var lastProcessedQr: String? = null
    private var lastProcessedTime: Long = 0
    private val COOLDOWN_MS = 3000L

    // Tiempo que el resultado permanece visible antes de resetear (ms)
    private val RESULT_DISPLAY_MS = 1500L
    private val mainHandler = Handler(Looper.getMainLooper())
    private var isProcessing = false

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startScanning()
        } else {
            Toast.makeText(this, R.string.camera_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    private val callback = BarcodeCallback { result ->
        val rawValue = result.text
        if (rawValue.isNotEmpty()) {
            processQrCode(rawValue)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        barcodeView = findViewById(R.id.barcodeView)
        tvScannedText = findViewById(R.id.tvScannedText)
        tvCurrentMode = findViewById(R.id.tvCurrentMode)
        fabSettings = findViewById(R.id.fabSettings)

        DatabaseInitializer.initializeDatabase(this)
        userRepository = UserRepository(this)

        fabSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startScanning()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onResume() {
        super.onResume()
        barcodeView.resume()
        resetScanDisplay()
        updateModeIndicator()
        lastProcessedQr = null
        lastProcessedTime = 0
        isProcessing = false
    }

    override fun onPause() {
        super.onPause()
        barcodeView.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        userRepository.close()
    }

    // ── Lógica de escaneo ────────────────────────────────────────────────────

    private fun processQrCode(qrString: String) {
        if (isProcessing) return

        val currentTime = System.currentTimeMillis()
        if (qrString == lastProcessedQr && (currentTime - lastProcessedTime) < COOLDOWN_MS) return

        isProcessing = true

        val qrData = QrParser.parseQrData(qrString)
        if (qrData == null || qrData.id == null || qrData.code == null) {
            showResultAndReset("✗ Formato QR inválido", "#FF9800")
            updateCooldown(qrString, currentTime)
            return
        }

        when (userRepository.getAppMode()) {
            AppMode.LOCAL -> processLocal(qrData.id, qrData.code, qrString, currentTime)
            AppMode.SERVER -> processServer(qrData.id, qrData.code, qrString, currentTime)
        }
    }

    /** Verificación en modo local contra SQLite. */
    private fun processLocal(consecutivo: Int, uuid: String, rawQr: String, time: Long) {
        val user = userRepository.findUserByConsecutivoAndUuid(consecutivo, uuid)
        if (user != null) {
            userRepository.deleteUser(user)
            showResultAndReset("✓ Entrada válida — #${user.consecutivo}", "#4CAF50")
        } else {
            showResultAndReset("✗ Entrada no válida", "#F44336")
        }
        updateCooldown(rawQr, time)
    }

    /**
     * Verificación en modo servidor contra API REST.
     * Se ejecuta en un coroutine para no bloquear la UI.
     */
    private fun processServer(consecutivo: Int, uuid: String, rawQr: String, time: Long) {
        showResult("⏳ Verificando en servidor...", "#2196F3")
        updateCooldown(rawQr, time)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("MainActivity", "Iniciando verificación API: id=$consecutivo, code=$uuid")
                val dbHelper = DatabaseHelper(this@MainActivity)
                val apiRepo = ApiRepository.fromConfig(dbHelper)

                Log.d("MainActivity", "Llamando a API...")
                val result = apiRepo.verifyAndConsume(consecutivo, uuid)
                Log.d("MainActivity", "Resultado: $result")

                dbHelper.close()

                runOnUiThread {
                    when (result) {
                        is ApiRepository.ApiResult.Success ->
                            showResultAndReset("✓ Entrada válida — #${result.user.consecutivo}", "#4CAF50")

                        is ApiRepository.ApiResult.NotFound ->
                            showResultAndReset("✗ Entrada no válida", "#F44336")

                        is ApiRepository.ApiResult.Error ->
                            showResultAndReset("✗ Error servidor: ${result.message}", "#F44336")
                    }
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error en processServer", e)
                runOnUiThread {
                    showResultAndReset("✗ Error de conexión: ${e.message}", "#F44336")
                }
            }
        }
    }

    // ── UI helpers ───────────────────────────────────────────────────────────

    private fun showResult(text: String, colorHex: String) {
        tvScannedText.text = text
        tvScannedText.setBackgroundColor(android.graphics.Color.parseColor(colorHex))
        tvScannedText.setTextColor(android.graphics.Color.WHITE)
    }

    /**
     * Muestra el resultado, espera [RESULT_DISPLAY_MS], hace un breve flash al
     * estado neutro (feedback visual de "nuevo escaneo") y reanuda la cámara.
     */
    private fun showResultAndReset(text: String, colorHex: String) {
        showResult(text, colorHex)
        mainHandler.removeCallbacksAndMessages(null)
        mainHandler.postDelayed({
            resetScanDisplay()
            isProcessing = false
        }, RESULT_DISPLAY_MS)
    }

    private fun resetScanDisplay() {
        tvScannedText.setBackgroundColor(android.graphics.Color.WHITE)
        tvScannedText.setTextColor(android.graphics.Color.BLACK)
        tvScannedText.text = getString(R.string.scan_prompt)
    }

    private fun updateModeIndicator() {
        val mode = userRepository.getAppMode()
        tvCurrentMode.text = "Modo: ${mode.displayName}"
    }

    private fun updateCooldown(qr: String, time: Long) {
        lastProcessedQr = qr
        lastProcessedTime = time
    }

    private fun startScanning() {
        barcodeView.decodeContinuous(callback)
        barcodeView.resume()
    }
}
