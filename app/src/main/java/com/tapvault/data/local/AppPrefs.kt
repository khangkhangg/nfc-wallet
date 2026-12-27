package com.tapvault.data.local

import android.content.Context

/** Small non-secret preference store (the vault passphrase lives in VaultKeyManager, not here). */
object AppPrefs {
    private const val PREFS = "tapvault_prefs"
    private const val KEY_BIOMETRIC = "biometric_lock"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun biometricEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_BIOMETRIC, false)

    fun setBiometricEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_BIOMETRIC, value).apply()
    }
}
