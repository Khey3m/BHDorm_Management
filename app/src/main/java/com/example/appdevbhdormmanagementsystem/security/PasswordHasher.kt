package com.example.appdevbhdormmanagementsystem.security

import java.security.MessageDigest
import java.security.SecureRandom
import org.bouncycastle.crypto.digests.SHA256Digest
import org.bouncycastle.crypto.generators.PKCS5S2ParametersGenerator
import org.bouncycastle.crypto.params.KeyParameter

object PasswordHasher {
    private const val ITERATIONS = 600_000
    private const val PREFIX = "pbkdf2-sha256"

    fun hash(password: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return listOf(PREFIX, ITERATIONS, hex(salt), hex(derive(password, salt, ITERATIONS))).joinToString("$")
    }

    fun isEncoded(value: String) = value.startsWith("$PREFIX$")

    fun verify(password: String, encoded: String): Boolean = try {
        val parts = encoded.split('$')
        require(parts.size == 4 && parts[0] == PREFIX)
        val iterations = parts[1].toInt()
        require(iterations in ITERATIONS..1_200_000)
        val salt = unhex(parts[2]); val expected = unhex(parts[3])
        require(salt.size == 16 && expected.size == 32)
        MessageDigest.isEqual(expected, derive(password, salt, iterations))
    } catch (_: IllegalArgumentException) { false }

    fun matchesLegacy(password: String, stored: String): Boolean =
        !isEncoded(stored) && MessageDigest.isEqual(password.toByteArray(Charsets.UTF_8), stored.toByteArray(Charsets.UTF_8))

    private fun derive(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val bytes = password.toByteArray(Charsets.UTF_8)
        try {
            val generator = PKCS5S2ParametersGenerator(SHA256Digest())
            generator.init(bytes, salt, iterations)
            return (generator.generateDerivedParameters(256) as KeyParameter).key
        } finally { bytes.fill(0) }
    }
    private fun hex(value: ByteArray) = value.joinToString("") { "%02x".format(it.toInt() and 255) }
    private fun unhex(value: String): ByteArray {
        require(value.length % 2 == 0 && value.matches(Regex("[0-9a-f]+")))
        return value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
