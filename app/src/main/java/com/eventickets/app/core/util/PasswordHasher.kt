package com.eventickets.app.core.util

import java.security.MessageDigest

/**
 * Hash de senha para o login local/mock — nunca persistimos senha em texto plano no Room,
 * mesmo sendo dado de demonstração. Numa integração real (Firebase Authentication ou outro
 * provedor), a senha nunca chega a este app: o hashing/validação fica inteiramente do lado do
 * provedor, e esta classe deixa de ser necessária.
 */
object PasswordHasher {
    fun hash(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
