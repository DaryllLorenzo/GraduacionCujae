package com.miapp.data.model

/**
 * Modos de operación de la aplicación.
 * LOCAL: verifica invitaciones contra la BD SQLite del dispositivo.
 * SERVER: verifica invitaciones contra el servidor PostgreSQL centralizado.
 */
enum class AppMode(val value: String, val displayName: String, val description: String) {
    LOCAL(
        "local",
        "Local",
        "Verifica las invitaciones contra la base de datos local del dispositivo. " +
            "Útil como respaldo cuando no hay acceso al servidor."
    ),
    SERVER(
        "server",
        "Servidor",
        "Verifica las invitaciones contra el servidor centralizado en red. " +
            "Modo principal para uso en el evento con todos los dispositivos sincronizados."
    )
}
