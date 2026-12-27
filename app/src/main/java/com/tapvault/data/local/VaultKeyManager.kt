package com.tapvault.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom

/**
 * Generates a random 256-bit passphrase for SQLCipher on first launch and stores it
 * inside EncryptedSharedPreferences, which is itself wrapped by a hardware-backed
 * master key (Android Keystore). The DB passphrase therefore never exists in plaintext
 * on disk.
 */
object VaultKeyManager {
    private const val PREFS = "tapvault_secure_prefs"
    private const val KEY_PASSPHRASE = "db_passphrase_hex"

    fun getOrCreatePassphrase(context: Context): ByteArray {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        val prefs = EncryptedSharedPreferences.create(
            context,
            PREFS,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

        prefs.getString(KEY_PASSPHRASE, null)?.let { return it.hexToBytes() }

        val fresh = ByteArray(32).also { SecureRandom().nextBytes(it) }
        prefs.edit().putString(KEY_PASSPHRASE, fresh.toHex()).apply()
        return fresh
    }

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
    private fun String.hexToBytes() =
        chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
