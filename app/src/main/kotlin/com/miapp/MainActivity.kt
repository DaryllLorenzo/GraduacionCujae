package com.miapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.miapp.data.database.DatabaseInitializer
import com.miapp.data.repository.UserRepository
import com.miapp.ui.settings.SettingsActivity
import com.miapp.util.QrParser

class MainActivity : AppCompatActivity() {

    private lateinit var barcodeView: DecoratedBarcodeView
    private lateinit var tvScannedText: TextView
    private lateinit var fabSettings: FloatingActionButton
    private lateinit var userRepository: UserRepository

    private var lastProcessedQr: String? = null
    private var lastProcessedTime: Long = 0
    private val COOLDOWN_MS = 3000L // 3 seconds cooldown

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
        fabSettings = findViewById(R.id.fabSettings)

        // Initialize database
        DatabaseInitializer.initializeDatabase(this)
        userRepository = UserRepository(this)

        // Setup settings button
        fabSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Check camera permission
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startScanning()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun processQrCode(qrString: String) {
        val currentTime = System.currentTimeMillis()
        
        // Check cooldown to prevent duplicate scans
        if (qrString == lastProcessedQr && (currentTime - lastProcessedTime) < COOLDOWN_MS) {
            return // Skip processing if same QR was recently processed
        }
        
        val qrData = QrParser.parseQrData(qrString)
        
        if (qrData != null && qrData.email != null) {
            val user = userRepository.findUserByEmail(qrData.email)
            
            if (user != null) {
                // User found - confirm and delete
                userRepository.deleteUser(user)
                tvScannedText.text = "✓ Confirmado - ${user.name} (${user.email})"
                tvScannedText.setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"))
                tvScannedText.setTextColor(android.graphics.Color.WHITE)
                
                // Update cooldown tracking
                lastProcessedQr = qrString
                lastProcessedTime = currentTime
            } else {
                // User not found - error
                tvScannedText.text = "✗ No hay coincidencias - Entrada no válida"
                tvScannedText.setBackgroundColor(android.graphics.Color.parseColor("#F44336"))
                tvScannedText.setTextColor(android.graphics.Color.WHITE)
                
                // Update cooldown tracking for invalid QRs too
                lastProcessedQr = qrString
                lastProcessedTime = currentTime
            }
        } else {
            // Invalid QR format
            tvScannedText.text = "✗ Formato QR inválido"
            tvScannedText.setBackgroundColor(android.graphics.Color.parseColor("#FF9800"))
            tvScannedText.setTextColor(android.graphics.Color.WHITE)
            
            // Update cooldown tracking for invalid format
            lastProcessedQr = qrString
            lastProcessedTime = currentTime
        }
    }

    private fun startScanning() {
        barcodeView.decodeContinuous(callback)
        barcodeView.resume()
    }

    override fun onResume() {
        super.onResume()
        barcodeView.resume()
        // Reset text color and cooldown on resume
        tvScannedText.setBackgroundColor(android.graphics.Color.WHITE)
        tvScannedText.setTextColor(android.graphics.Color.BLACK)
        tvScannedText.text = getString(R.string.scan_prompt)
        lastProcessedQr = null
        lastProcessedTime = 0
    }

    override fun onPause() {
        super.onPause()
        barcodeView.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        userRepository.close()
    }
}
