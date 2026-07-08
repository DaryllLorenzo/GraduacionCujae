package com.miapp.data.model

data class User(
    val id: Int = 0,
    val consecutivo: Int,
    val uuid: String,
    val status: String = "active"
)
