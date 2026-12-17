package com.example.appdevbhdormmanagementsystem

import com.example.appdevbhdormmanagementsystem.security.PasswordHasher
import org.junit.Assert.*
import org.junit.Test
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PasswordHasherTest {
    @Test fun saltedHashesVerifyWithoutStoringThePassword() {
        val password = "Spaces and unicode ₱ café!"
        val first = PasswordHasher.hash(password)
        val second = PasswordHasher.hash(password)
        assertNotEquals(first, second)
        assertFalse(first.contains(password))
        assertTrue(PasswordHasher.verify(password, first))
        assertFalse(PasswordHasher.verify(password.trim() + "x", first))
    }
    @Test fun encodingMatchesIndependentJcaPbkdf2Sha256() {
        val password = "Reference password 42!"
        val encoded = PasswordHasher.hash(password).split('$')
        val salt = encoded[2].chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val expected = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(PBEKeySpec(password.toCharArray(), salt, 600_000, 256)).encoded
        assertEquals(expected.joinToString("") { "%02x".format(it.toInt() and 255) }, encoded[3])
    }
    @Test fun malformedAndWeakEncodingsFailClosed() {
        for (value in listOf("plain", "pbkdf2-sha256", "pbkdf2-sha256\$1\$00\$00", "pbkdf2-sha256\$999999999\$zz\$zz")) assertFalse(PasswordHasher.verify("password", value))
    }
    @Test fun legacyComparisonDoesNotTreatAnEncodedValueAsPlaintext() {
        assertTrue(PasswordHasher.matchesLegacy("old password", "old password"))
        assertFalse(PasswordHasher.matchesLegacy("old password ", "old password"))
        assertFalse(PasswordHasher.matchesLegacy("pbkdf2-sha256\$bad", "pbkdf2-sha256\$bad"))
    }
}
