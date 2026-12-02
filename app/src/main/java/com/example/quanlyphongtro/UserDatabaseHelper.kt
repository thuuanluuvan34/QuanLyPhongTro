package com.example.quanlyphongtro

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.Cursor
import android.database.sqlite.SQLiteOpenHelper
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

sealed class LoginResult {
    data class Success(
        val userId: Long,
        val username: String,
        val role: String
    ) : LoginResult()

    data class Locked(val seconds: Long) : LoginResult()
    object Invalid : LoginResult()
}

class UserDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "user_management.db"
        private const val DATABASE_VERSION = 3

        const val TABLE_USERS = "users"
        const val COLUMN_ID = "id"
        const val COLUMN_USERNAME = "username"
        const val COLUMN_PASSWORD_HASH = "password_hash"
        const val COLUMN_SALT = "salt"
        const val COLUMN_ROLE = "role"
        const val COLUMN_FULL_NAME = "full_name"
        const val COLUMN_PHONE = "phone"
        const val COLUMN_STATUS = "status"

        private const val ITERATIONS = 250000
        private const val MAX_ATTEMPTS = 5
        private const val LOCK_TIME_MS = 5 * 60 * 1000L
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                salt TEXT NOT NULL,
                role TEXT NOT NULL CHECK(role IN ('ADMIN','OWNER','TENANT')),
                full_name TEXT NOT NULL,
                phone TEXT NOT NULL DEFAULT '',
                status TEXT NOT NULL DEFAULT 'ACTIVE',
                failed_attempts INTEGER NOT NULL DEFAULT 0,
                locked_until INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        createUser(db, "admin", "admin123", "ADMIN", "System Administrator", "0900000000")
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            db.execSQL(
                "ALTER TABLE users ADD COLUMN failed_attempts INTEGER NOT NULL DEFAULT 0"
            )
            db.execSQL(
                "ALTER TABLE users ADD COLUMN locked_until INTEGER NOT NULL DEFAULT 0"
            )
        }
        if (oldVersion < 3) {
            db.execSQL("CREATE TABLE IF NOT EXISTS users_new (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE, password_hash TEXT NOT NULL, salt TEXT NOT NULL, role TEXT NOT NULL CHECK(role IN ('ADMIN','OWNER','TENANT')), full_name TEXT NOT NULL, phone TEXT NOT NULL DEFAULT '', status TEXT NOT NULL DEFAULT 'ACTIVE', failed_attempts INTEGER NOT NULL DEFAULT 0, locked_until INTEGER NOT NULL DEFAULT 0)")
            db.execSQL("INSERT OR IGNORE INTO users_new SELECT id, username, password_hash, salt, role, full_name, phone, status, failed_attempts, locked_until FROM users")
            db.execSQL("DROP TABLE users")
            db.execSQL("ALTER TABLE users_new RENAME TO users")
        }
    }

    private fun generateSalt(): ByteArray =
        ByteArray(32).also { SecureRandom().nextBytes(it) }

    private fun hashPassword(
        password: String,
        salt: ByteArray
    ): String {
        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            ITERATIONS,
            256
        )

        return try {
            val bytes = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded

            try {
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } finally {
                bytes.fill(0)
            }
        } finally {
            spec.clearPassword()
        }
    }

    private fun verifyPassword(
        password: String,
        storedHash: String,
        storedSalt: String
    ): Boolean {
        val salt = Base64.decode(storedSalt, Base64.NO_WRAP)
        val calculated = Base64.decode(
            hashPassword(password, salt),
            Base64.NO_WRAP
        )
        val expected = Base64.decode(
            storedHash,
            Base64.NO_WRAP
        )

        return MessageDigest.isEqual(calculated, expected)
    }

    private fun validPassword(password: String): Boolean =
        password.length >= 6 &&
                password.any { it.isUpperCase() } &&
                password.any { it.isLowerCase() } &&
                password.any { !it.isLetterOrDigit() }

    private fun createUser(
        db: SQLiteDatabase,
        username: String,
        password: String,
        role: String,
        fullName: String,
        phone: String
    ): Boolean {
        val salt = generateSalt()
        val values = ContentValues().apply {
            put(COLUMN_USERNAME, username.trim())
            put(COLUMN_PASSWORD_HASH, hashPassword(password, salt))
            put(
                COLUMN_SALT,
                Base64.encodeToString(salt, Base64.NO_WRAP)
            )
            put(COLUMN_ROLE, role)
            put(COLUMN_FULL_NAME, fullName.trim())
            put(COLUMN_PHONE, phone.trim())
            put(COLUMN_STATUS, "ACTIVE")
        }

        return db.insert(TABLE_USERS, null, values) != -1L
    }

    @Synchronized
    fun hasAdmin(): Boolean {
        readableDatabase.rawQuery(
            "SELECT 1 FROM users WHERE role = 'ADMIN' LIMIT 1",
            null
        ).use {
            return it.moveToFirst()
        }
    }

    // Only for initial local setup.
    @Synchronized
    fun createInitialAdmin(
        username: String,
        password: String
    ): Boolean {
        if (username.trim().length < 3 || !validPassword(password)) {
            return false
        }

        val db = writableDatabase
        db.beginTransaction()

        return try {
            val adminExists = db.rawQuery(
                "SELECT 1 FROM users WHERE role = 'ADMIN' LIMIT 1",
                null
            ).use { it.moveToFirst() }

            if (adminExists) {
                false
            } else {
                val created = createUser(
                    db,
                    username,
                    password,
                    "ADMIN",
                    "System Administrator",
                    ""
                )

                if (created) db.setTransactionSuccessful()
                created
            }
        } finally {
            db.endTransaction()
        }
    }

    fun registerUser(
        username: String,
        password: String,
        fullName: String,
        phone: String,
        role: String = "TENANT"
    ): Boolean {
        if (
            username.trim().length < 3 ||
            fullName.isBlank() ||
            !validPassword(password)
        ) return false

        return createUser(
            writableDatabase,
            username,
            password,
            role,
            fullName,
            phone
        )
    }

    @Synchronized
    fun ensureDefaultAdminExists() {
        if (!hasAdmin()) {
            createUser(
                writableDatabase,
                "admin",
                "admin123",
                "ADMIN",
                "System Administrator",
                "0900000000"
            )
        }
    }

    @Synchronized
    fun authenticateUser(
        username: String,
        password: String
    ): LoginResult {
        ensureDefaultAdminExists()
        val db = writableDatabase

        db.rawQuery(
            """
            SELECT id, username, password_hash, salt,
                   role, failed_attempts, locked_until
            FROM users
            WHERE username = ? AND status = 'ACTIVE'
            """.trimIndent(),
            arrayOf(username.trim())
        ).use { cursor ->

            if (!cursor.moveToFirst()) {
                return LoginResult.Invalid
            }

            val id = cursor.getLong(0)
            val actualUsername = cursor.getString(1)
            val storedHash = cursor.getString(2)
            val storedSalt = cursor.getString(3)
            val role = cursor.getString(4)
            val attempts = cursor.getInt(5)
            val lockedUntil = cursor.getLong(6)

            val now = System.currentTimeMillis()

            if (lockedUntil > now) {
                return LoginResult.Locked(
                    (lockedUntil - now + 999) / 1000
                )
            }

            val correct = try {
                verifyPassword(
                    password,
                    storedHash,
                    storedSalt
                )
            } catch (e: Exception) {
                false
            }

            if (!correct) {
                val newAttempts =
                    if (lockedUntil > 0 && lockedUntil <= now) {
                        1
                    } else {
                        attempts + 1
                    }

                val values = ContentValues().apply {
                    if (newAttempts >= MAX_ATTEMPTS) {
                        put("failed_attempts", MAX_ATTEMPTS)
                        put("locked_until", now + LOCK_TIME_MS)
                    } else {
                        put("failed_attempts", newAttempts)
                        put("locked_until", 0L)
                    }
                }

                db.update(
                    TABLE_USERS,
                    values,
                    "id = ?",
                    arrayOf(id.toString())
                )

                return if (newAttempts >= MAX_ATTEMPTS) {
                    LoginResult.Locked(LOCK_TIME_MS / 1000)
                } else {
                    LoginResult.Invalid
                }
            }

            val reset = ContentValues().apply {
                put("failed_attempts", 0)
                put("locked_until", 0L)
            }

            db.update(
                TABLE_USERS,
                reset,
                "id = ?",
                arrayOf(id.toString())
            )

            return LoginResult.Success(
                id,
                actualUsername,
                role
            )
        }
    }

    fun isActiveUser(
        userId: Long,
        requiredRole: String
    ): Boolean {
        readableDatabase.rawQuery(
            """
            SELECT 1 FROM users
            WHERE id = ?
            AND role = ?
            AND status = 'ACTIVE'
            LIMIT 1
            """.trimIndent(),
            arrayOf(userId.toString(), requiredRole)
        ).use {
            return it.moveToFirst()
        }
    }

    fun getTotalUsers(): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_USERS", null
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    // Compatibility with existing AdminUsersActivity screens.
    // Caller must close the returned Cursor.
    // Only call this from an authenticated ADMIN screen.
    fun getAllUsers(): Cursor = readableDatabase.rawQuery(
        "SELECT * FROM $TABLE_USERS", null
    )

    fun updateUserAdmin(userId: Long, fullName: String, phone: String, status: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FULL_NAME, fullName.trim())
            put(COLUMN_PHONE, phone.trim())
            put(COLUMN_STATUS, status)
        }
        val rows = db.update(TABLE_USERS, values, "$COLUMN_ID = ?", arrayOf(userId.toString()))
        db.close()
        return rows > 0
    }

    fun resetUserPasswordAdmin(userId: Long, newPassword: String): Boolean {
        if (!validPassword(newPassword)) return false
        val db = writableDatabase
        val salt = generateSalt()
        val values = ContentValues().apply {
            put(COLUMN_PASSWORD_HASH, hashPassword(newPassword, salt))
            put(COLUMN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            put("failed_attempts", 0)
            put("locked_until", 0L)
        }
        val rows = db.update(TABLE_USERS, values, "$COLUMN_ID = ?", arrayOf(userId.toString()))
        db.close()
        return rows > 0
    }

    fun deleteUserAdmin(userId: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_USERS, "$COLUMN_ID = ?", arrayOf(userId.toString()))
        db.close()
        return rows > 0
    }

    fun authenticateOrRegisterGoogleUser(email: String, fullName: String): LoginResult {
        val db = writableDatabase
        db.rawQuery("SELECT id, username, role FROM users WHERE username = ?", arrayOf(email.trim())).use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(0)
                val uname = cursor.getString(1)
                val role = cursor.getString(2)
                db.close()
                return LoginResult.Success(id, uname, role)
            }
        }

        val salt = generateSalt()
        val dummyPass = "GoogleAuth@12345"
        val values = ContentValues().apply {
            put(COLUMN_USERNAME, email.trim())
            put(COLUMN_PASSWORD_HASH, hashPassword(dummyPass, salt))
            put(COLUMN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            put(COLUMN_ROLE, "TENANT")
            put(COLUMN_FULL_NAME, fullName.trim())
            put(COLUMN_PHONE, "0900000000")
            put(COLUMN_STATUS, "ACTIVE")
        }
        val newId = db.insert(TABLE_USERS, null, values)
        db.close()
        return if (newId != -1L) {
            LoginResult.Success(newId, email.trim(), "TENANT")
        } else {
            LoginResult.Invalid
        }
    }

    fun getAllOwnerUsernames(): List<String> {
        val list = mutableListOf<String>()
        readableDatabase.rawQuery("SELECT username FROM users WHERE role = 'OWNER' AND status = 'ACTIVE'", null).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(cursor.getString(0))
            }
        }
        return list
    }

    fun verifyAndResetPassword(username: String, fullName: String, phone: String, newPassword: String): Boolean {
        if (!validPassword(newPassword)) return false
        val db = writableDatabase
        var userId = -1L
        db.rawQuery("SELECT id FROM users WHERE username = ? AND full_name = ? AND phone = ?", arrayOf(username.trim(), fullName.trim(), phone.trim())).use { cursor ->
            if (cursor.moveToFirst()) {
                userId = cursor.getLong(0)
            }
        }

        if (userId == -1L) {
            db.close()
            return false
        }

        val salt = generateSalt()
        val hash = hashPassword(newPassword, salt)
        val values = ContentValues().apply {
            put(COLUMN_PASSWORD_HASH, hash)
            put(COLUMN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
        }
        val rows = db.update(TABLE_USERS, values, "id = ?", arrayOf(userId.toString()))
        db.close()
        return rows > 0
    }
}
