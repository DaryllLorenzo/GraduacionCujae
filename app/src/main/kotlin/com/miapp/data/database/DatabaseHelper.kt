package com.miapp.data.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.miapp.data.model.AppMode
import com.miapp.data.model.User

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "graduation.db"
        private const val DATABASE_VERSION = 2

        // Tabla de usuarios
        const val TABLE_USERS = "users"
        const val COLUMN_ID = "id"
        const val COLUMN_CONSECUTIVO = "consecutivo"
        const val COLUMN_UUID = "uuid"
        const val COLUMN_STATUS = "status"

        // Tabla de configuración de la app
        const val TABLE_CONFIG = "app_config"
        const val CONFIG_KEY = "key"
        const val CONFIG_VALUE = "value"

        // Clave para el modo activo
        const val KEY_APP_MODE = "app_mode"

        // Credenciales del servidor (guardadas en la tabla config)
        const val KEY_SERVER_HOST = "server_host"
        const val KEY_SERVER_PORT = "server_port"
        const val KEY_SERVER_DB = "server_db"
        const val KEY_SERVER_USER = "server_user"
        const val KEY_SERVER_PASSWORD = "server_password"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Tabla de usuarios
        db.execSQL("""
            CREATE TABLE $TABLE_USERS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CONSECUTIVO INTEGER NOT NULL UNIQUE,
                $COLUMN_UUID TEXT NOT NULL UNIQUE,
                $COLUMN_STATUS TEXT DEFAULT 'active'
            )
        """.trimIndent())

        db.execSQL("CREATE INDEX idx_consecutivo ON $TABLE_USERS($COLUMN_CONSECUTIVO)")

        // Tabla de configuración clave-valor
        db.execSQL("""
            CREATE TABLE $TABLE_CONFIG (
                $CONFIG_KEY TEXT PRIMARY KEY,
                $CONFIG_VALUE TEXT NOT NULL
            )
        """.trimIndent())

        // Insertar modo por defecto: LOCAL
        db.execSQL("INSERT INTO $TABLE_CONFIG ($CONFIG_KEY, $CONFIG_VALUE) VALUES ('$KEY_APP_MODE', '${AppMode.LOCAL.value}')")

        // Insertar valores por defecto de credenciales del servidor
        db.execSQL("INSERT INTO $TABLE_CONFIG ($CONFIG_KEY, $CONFIG_VALUE) VALUES ('$KEY_SERVER_HOST', '192.168.1.100')")
        db.execSQL("INSERT INTO $TABLE_CONFIG ($CONFIG_KEY, $CONFIG_VALUE) VALUES ('$KEY_SERVER_PORT', '5432')")
        db.execSQL("INSERT INTO $TABLE_CONFIG ($CONFIG_KEY, $CONFIG_VALUE) VALUES ('$KEY_SERVER_DB', 'graduation')")
        db.execSQL("INSERT INTO $TABLE_CONFIG ($CONFIG_KEY, $CONFIG_VALUE) VALUES ('$KEY_SERVER_USER', 'postgres')")
        db.execSQL("INSERT INTO $TABLE_CONFIG ($CONFIG_KEY, $CONFIG_VALUE) VALUES ('$KEY_SERVER_PASSWORD', '')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONFIG")
        onCreate(db)
    }

    // ── Usuarios ─────────────────────────────────────────────────────────────

    fun insertUser(consecutivo: Int, uuid: String): Long {
        val values = ContentValues().apply {
            put(COLUMN_CONSECUTIVO, consecutivo)
            put(COLUMN_UUID, uuid)
            put(COLUMN_STATUS, "active")
        }
        return writableDatabase.insert(TABLE_USERS, null, values)
    }

    /**
     * Busca un usuario por consecutivo y verifica que el uuid coincida.
     * Devuelve el usuario solo si ambos campos coinciden y el status es 'active'.
     */
    fun findUserByConsecutivoAndUuid(consecutivo: Int, uuid: String): User? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE $COLUMN_CONSECUTIVO = ? AND $COLUMN_UUID = ? AND $COLUMN_STATUS = 'active'",
            arrayOf(consecutivo.toString(), uuid)
        )
        return if (cursor.moveToFirst()) {
            val user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                consecutivo = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CONSECUTIVO)),
                uuid = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_UUID)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS))
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun deleteUser(user: User): Int {
        return writableDatabase.delete(TABLE_USERS, "$COLUMN_ID = ?", arrayOf(user.id.toString()))
    }

    fun getAllUsers(): List<User> {
        val users = mutableListOf<User>()
        val cursor = readableDatabase.query(TABLE_USERS, null, null, null, null, null, "$COLUMN_CONSECUTIVO ASC")
        if (cursor.moveToFirst()) {
            do {
                users.add(
                    User(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        consecutivo = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CONSECUTIVO)),
                        uuid = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_UUID)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return users
    }

    /** Borra todos los usuarios (para reiniciar seeders). No toca la tabla config. */
    fun resetUsers() {
        writableDatabase.delete(TABLE_USERS, null, null)
    }

    fun getUserCount(): Int {
        val cursor = readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_USERS", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        return count
    }

    // ── Configuración ─────────────────────────────────────────────────────────

    fun getConfigValue(key: String): String? {
        val cursor = readableDatabase.rawQuery(
            "SELECT $CONFIG_VALUE FROM $TABLE_CONFIG WHERE $CONFIG_KEY = ?",
            arrayOf(key)
        )
        return if (cursor.moveToFirst()) {
            val value = cursor.getString(0)
            cursor.close()
            value
        } else {
            cursor.close()
            null
        }
    }

    fun setConfigValue(key: String, value: String) {
        val values = ContentValues().apply {
            put(CONFIG_KEY, key)
            put(CONFIG_VALUE, value)
        }
        writableDatabase.insertWithOnConflict(TABLE_CONFIG, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getAppMode(): AppMode {
        val value = getConfigValue(KEY_APP_MODE) ?: AppMode.LOCAL.value
        return AppMode.entries.firstOrNull { it.value == value } ?: AppMode.LOCAL
    }

    fun setAppMode(mode: AppMode) {
        setConfigValue(KEY_APP_MODE, mode.value)
    }
}
