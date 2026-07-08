package com.miapp.util

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.miapp.data.model.QrData

object QrParser {
    private val gson = Gson()

    /**
     * Parsea el contenido del QR. Formato esperado:
     * {"id": 1, "code": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"}
     *
     * Devuelve null si el formato no es válido o faltan campos obligatorios.
     */
    fun parseQrData(qrString: String): QrData? {
        return try {
            val data = gson.fromJson(qrString, QrData::class.java)
            // Validar que ambos campos están presentes
            if (data?.id != null && !data.code.isNullOrBlank()) data else null
        } catch (e: JsonSyntaxException) {
            null
        }
    }
}
