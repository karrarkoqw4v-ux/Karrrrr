package com.kariivoi.app.data

import java.security.MessageDigest

/** Local prototype authentication only. Production accounts must be verified by a trusted server. */
class AuthRepository(private val dao: UserDao) {
    suspend fun register(name: String, username: String, email: String, password: String): Result<Unit> = runCatching {
        require(name.isNotBlank() && username.length >= 3 && email.contains("@") && password.length >= 8) { "تحقق من البيانات المدخلة" }
        require(dao.byEmail(email.trim().lowercase()) == null) { "البريد الإلكتروني مستخدم" }
        require(dao.byUsername(username.trim().lowercase()) == null) { "اسم المستخدم مستخدم" }
        dao.insert(UserEntity(displayName = name.trim(), username = username.trim().lowercase(), email = email.trim().lowercase(), passwordHash = sha256(password)))
    }.map { Unit }

    suspend fun login(identifier: String, password: String): Result<UserEntity> = runCatching {
        val key = identifier.trim().lowercase()
        val user = if (key.contains("@")) dao.byEmail(key) else dao.byUsername(key)
        require(user != null && user.passwordHash == sha256(password)) { "بيانات الدخول غير صحيحة" }
        user
    }

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
}
