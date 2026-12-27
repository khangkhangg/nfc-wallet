package com.tapvault

import android.app.Application

class TapVaultApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Load SQLCipher's native lib before any encrypted DB is opened.
        // NOTE: preview-only duplicate of the fix owned by PR #3; this branch
        // exists purely to produce a runnable APK of the restyle and is disposable.
        System.loadLibrary("sqlcipher")
    }
}
