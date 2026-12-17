package com.example.appdevbhdormmanagementsystem.security

import androidx.room.withTransaction
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import com.example.appdevbhdormmanagementsystem.database.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(private val db: AppDatabase) {
    suspend fun register(username: String, password: String) {
        require(username.matches(Regex("[A-Za-z0-9_.-]{3,40}"))) { "Use a username with 3–40 letters, numbers, dots, underscores or hyphens." }
        require(password.length in 12..128) { "Use a password with 12–128 characters." }
        val encoded = withContext(Dispatchers.Default) { PasswordHasher.hash(password) }
        db.withTransaction {
            require(db.userDao().getUserByUsername(username) == null) { "That username is already registered." }
            db.userDao().insertUser(UserEntity(username, encoded))
        }
    }

    suspend fun signIn(username: String, password: String): Boolean {
        if (password.length > 128) return false
        val user = db.userDao().getUserByUsername(username) ?: return false
        val encoded = PasswordHasher.isEncoded(user.password)
        val matches = withContext(Dispatchers.Default) {
            if (encoded) PasswordHasher.verify(password, user.password)
            else PasswordHasher.matchesLegacy(password, user.password)
        }
        if (!matches) return false
        val upgraded = if (encoded) null else withContext(Dispatchers.Default) { PasswordHasher.hash(password) }
        return db.withTransaction {
            val current = db.userDao().getUserByUsername(username)
            if (current?.password != user.password) false
            else { if (upgraded != null) db.userDao().insertUser(user.copy(password = upgraded)); true }
        }
    }
}
