package com.tapvault

import android.nfc.NfcAdapter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.tapvault.nfc.ReaderModeController
import com.tapvault.nfc.TagEvents
import com.tapvault.ui.TapVaultRoot
import com.tapvault.ui.theme.TapVaultTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var adapter: NfcAdapter? = null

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

        setContent {
            TapVaultTheme {
                TapVaultRoot(
                    nfcAvailable = adapter != null,
                    nfcEnabled = adapter?.isEnabled == true
                )
            }
        }

        // While resumed, keep reader mode in sync with the controller. The Emulate
        // screen flips this off so Host Card Emulation can take over the NFC radio.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                ReaderModeController.enabled.collect { on ->
                    if (on) adapter?.enableReaderMode(this@MainActivity, readerCallback, readerFlags, null)
                    else adapter?.disableReaderMode(this@MainActivity)
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        adapter?.disableReaderMode(this)
    }
}
