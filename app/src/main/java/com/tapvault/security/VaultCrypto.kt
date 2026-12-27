package com.tapvault.security

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Password-based AES-256-GCM for the `.vault` backup file, so a backup is portable to
 * another device and useless without the password.
 *
 * File layout: MAGIC(5) | salt(16) | iv(12) | ciphertext+GCMtag.
 * Key derivation: PBKDF2WithHmacSHA256, 150k iterations.
 */
object VaultCrypto {
    private val MAGIC = "TVLT1".toByteArray(Charsets.US_ASCII)
    private const val SALT_LEN = 16
    private const val IV_LEN = 12
    private const val ITERATIONS = 150_000
    private const val KEY_BITS = 256
    private const val TAG_BITS = 128

    class BadPasswordException(message: String) : Exception(message)

    fun encrypt(plain: ByteArray, password: CharArray): ByteArray {
        val rnd = SecureRandom()
        val salt = ByteArray(SALT_LEN).also { rnd.nextBytes(it) }
        val iv = ByteArray(IV_LEN).also { rnd.nextBytes(it) }
        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        }
        val ct = cipher.doFinal(plain)
        return MAGIC + salt + iv + ct
    }

    fun decrypt(blob: ByteArray, password: CharArray): ByteArray {
        val header = MAGIC.size + SALT_LEN + IV_LEN
        if (blob.size <= header || !blob.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)) {
            throw BadPasswordException("This file isn't an NFCVault backup.")
        }
        val salt = blob.copyOfRange(MAGIC.size, MAGIC.size + SALT_LEN)
        val iv = blob.copyOfRange(MAGIC.size + SALT_LEN, header)
        val ct = blob.copyOfRange(header, blob.size)
        val key = deriveKey(password, salt)
        return try {
            Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
            }.doFinal(ct)
        } catch (e: Exception) {
            // A wrong password fails the GCM tag check with AEADBadTagException.
            throw BadPasswordException("Wrong password, or the backup is corrupt.")
        }
    }

    private fun deriveKey(password: CharArray, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, ITERATIONS, KEY_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val bytes = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return SecretKeySpec(bytes, "AES")
    }
}
