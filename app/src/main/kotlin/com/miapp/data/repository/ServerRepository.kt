package com.miapp.data.repository

import com.miapp.data.database.DatabaseHelper
import com.miapp.data.model.User
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

/**
 * Repositorio que verifica invitaciones contra el servidor PostgreSQL centralizado.
 * La conexión se establece con las credenciales guardadas en la tabla app_config.
 *
 * IMPORTANTE: Las operaciones de red/BD deben llamarse siempre desde un hilo
 * secundario (no en el Main Thread). MainActivity las ejecuta en un Thread separado.
 */
class ServerRepository(
    private val host: String,
    private val port: String,
    private val database: String,
    private val user: String,
    private val password: String
) {

    private var connection: Connection? = null

    /**
     * Resultado de una operación contra el servidor.
     */
    sealed class ServerResult {
        data class Success(val user: User) : ServerResult()
        object NotFound : ServerResult()
        data class Error(val message: String) : ServerResult()
    }

    /**
     * Abre la conexión JDBC a PostgreSQL.
     * Lanza SQLException si no puede conectar.
     */
    @Throws(SQLException::class, ClassNotFoundException::class)
    fun connect() {
        Class.forName("org.postgresql.Driver")
        val url = "jdbc:postgresql://$host:$port/$database"
        connection = DriverManager.getConnection(url, user, password)
    }

    /**
     * Verifica la invitación en el servidor:
     * busca por consecutivo y comprueba que uuid coincida.
     * Si el usuario existe y está activo, lo marca como usado (status = 'used').
     */
    fun verifyAndConsume(consecutivo: Int, uuid: String): ServerResult {
        val conn = connection ?: return ServerResult.Error("Sin conexión al servidor")

        return try {
            // Buscar usuario activo con consecutivo y uuid coincidentes
            val selectSql = """
                SELECT id, consecutivo, uuid, status
                FROM users
                WHERE consecutivo = ? AND uuid = ? AND status = 'active'
            """.trimIndent()

            val selectStmt = conn.prepareStatement(selectSql)
            selectStmt.setInt(1, consecutivo)
            selectStmt.setString(2, uuid)
            val rs = selectStmt.executeQuery()

            if (rs.next()) {
                val foundUser = User(
                    id = rs.getInt("id"),
                    consecutivo = rs.getInt("consecutivo"),
                    uuid = rs.getString("uuid"),
                    status = rs.getString("status")
                )
                rs.close()
                selectStmt.close()

                // Marcar como usado para que no pueda entrar de nuevo
                val updateSql = "UPDATE users SET status = 'used' WHERE id = ?"
                val updateStmt = conn.prepareStatement(updateSql)
                updateStmt.setInt(1, foundUser.id)
                updateStmt.executeUpdate()
                updateStmt.close()

                ServerResult.Success(foundUser)
            } else {
                rs.close()
                selectStmt.close()
                ServerResult.NotFound
            }
        } catch (e: SQLException) {
            ServerResult.Error("Error de BD: ${e.message}")
        }
    }

    fun disconnect() {
        try {
            connection?.close()
        } catch (_: SQLException) {}
        connection = null
    }

    fun isConnected(): Boolean {
        return try {
            connection?.isValid(2) == true
        } catch (_: SQLException) {
            false
        }
    }

    companion object {
        /**
         * Crea un ServerRepository a partir de los valores guardados en la BD local.
         */
        fun fromConfig(dbHelper: DatabaseHelper): ServerRepository {
            return ServerRepository(
                host = dbHelper.getConfigValue(DatabaseHelper.KEY_SERVER_HOST) ?: "192.168.1.100",
                port = dbHelper.getConfigValue(DatabaseHelper.KEY_SERVER_PORT) ?: "5432",
                database = dbHelper.getConfigValue(DatabaseHelper.KEY_SERVER_DB) ?: "graduation",
                user = dbHelper.getConfigValue(DatabaseHelper.KEY_SERVER_USER) ?: "postgres",
                password = dbHelper.getConfigValue(DatabaseHelper.KEY_SERVER_PASSWORD) ?: ""
            )
        }
    }
}
