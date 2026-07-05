package com.miapp.data.model

data class User(
    val id: Int = 0,
    val name: String,
    val email: String,
    val status: String = "active"
)
