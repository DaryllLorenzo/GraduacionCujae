package com.miapp.util

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.miapp.data.model.QrData

object QrParser {
    private val gson = Gson()

    fun parseQrData(qrString: String): QrData? {
        return try {
            gson.fromJson(qrString, QrData::class.java)
        } catch (e: JsonSyntaxException) {
            null
        }
    }
}
