package com.tapvault

import android.app.Application

class TapVaultApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // The SQLCipher (net.zetetic:sqlcipher-android) native library must be loaded
        // once, before any encrypted database is opened. Without this the first query
        // against the vault throws UnsatisfiedLinkError and the app crashes on launch.
        System.loadLibrary("sqlcipher")
    }
}
