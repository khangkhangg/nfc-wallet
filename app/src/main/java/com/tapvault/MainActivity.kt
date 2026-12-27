package com.tapvault

import android.nfc.NfcAdapter
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.tapvault.data.local.AppPrefs
import com.tapvault.nfc.ReaderModeController
import com.tapvault.nfc.TagEvents
import com.tapvault.security.BiometricAuth
import com.tapvault.ui.TapVaultRoot
import com.tapvault.ui.screens.LockScreen
import com.tapvault.ui.theme.TapVaultTheme
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {

    private var adapter: NfcAdapter? = null
    private val locked = mutableStateOf(false)

    private val readerCallback = NfcAdapter.ReaderCallback { tag ->
        TagEvents.tags.tryEmit(tag)
    }

    private val readerFlags =
        NfcAdapter.FLAG_READER_NFC_A or
            NfcAdapter.FLAG_READER_NFC_B or
            NfcAdapter.FLAG_READER_NFC_F or
            NfcAdapter.FLAG_READER_NFC_V

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        adapter = NfcAdapter.getDefaultAdapter(this)
        locked.value = AppPrefs.biometricEnabled(this) && BiometricAuth.canAuthenticate(this)

        setContent {
            TapVaultTheme {
                if (locked.value) {
                    LockScreen(onUnlock = { promptUnlock() })
                    LaunchedEffect(Unit) { promptUnlock() }
                } else {
                    TapVaultRoot(
                        nfcAvailable = adapter != null,
                        nfcEnabled = adapter?.isEnabled == true
                    )
                }
            }
        }

        // Keep reader mode in sync with the controller while resumed (Emulate flips it off for HCE).
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                ReaderModeController.enabled.collect { on ->
                    if (on) adapter?.enableReaderMode(this@MainActivity, readerCallback, readerFlags, null)
                    else adapter?.disableReaderMode(this@MainActivity)
                }
            }
        }
    }

    private fun promptUnlock() {
        BiometricAuth.authenticate(this, onSuccess = { locked.value = false })
    }

    override fun onPause() {
        super.onPause()
        adapter?.disableReaderMode(this)
    }

    override fun onStop() {
        super.onStop()
        // Re-lock when the app leaves the foreground, if the user enabled biometric lock.
        if (AppPrefs.biometricEnabled(this) && BiometricAuth.canAuthenticate(this)) {
            locked.value = true
        }
    }
}
