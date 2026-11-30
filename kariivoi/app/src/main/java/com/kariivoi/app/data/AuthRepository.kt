package com.kariivoi.app.data

import java.security.SecureRandom
import java.security.spec.InvalidKeySpecException
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import android.util.Base64

/** Local prototype authentication only. Production accounts must be verified by a trusted server. */
class AuthRepository(private val dao: UserDao) {
    suspend fun register(name: String, username: String, email: String, password: String): Result<Unit> {
        return try {
            require(name.isNotBlank() && username.length >= 3 && email.contains("@") && password.length >= 8) { "تحقق من البيانات المدخلة" }
            require(dao.byEmail(email.trim().lowercase()) == null) { "البريد الإلكتروني مستخدم" }
            require(dao.byUsername(username.trim().lowercase()) == null) { "اسم المستخدم مستخدم" }
            val salt = newSalt()
            dao.insert(
                UserEntity(
                    displayName = name.trim(),
                    username = username.trim().lowercase(),
                    email = email.trim().lowercase(),
                    passwordHash = hash(password, salt),
                    passwordSalt = Base64.encodeToString(salt, Base64.NO_WRAP)
                )
            )
            Result.success(Unit)
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        }
    }

    suspend fun login(identifier: String, password: String): Result<UserEntity> {
        return try {
            val key = identifier.trim().lowercase()
            val user = if (key.contains("@")) dao.byEmail(key) else dao.byUsername(key)
            require(user != null) { "بيانات الدخول غير صحيحة" }
            val salt = Base64.decode(user.passwordSalt, Base64.NO_WRAP)
            require(user.passwordHash == hash(password, salt)) { "بيانات الدخول غير صحيحة" }
            Result.success(user)
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: InvalidKeySpecException) {
            Result.failure(e)
        }
    }

    private fun newSalt(): ByteArray = ByteArray(16).also { SecureRandom().nextBytes(it) }

    private fun hash(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec)
        return Base64.encodeToString(key.encoded, Base64.NO_WRAP)
    }
}
