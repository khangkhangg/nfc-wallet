package com.tapvault.nfc

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Reader mode and Host Card Emulation are mutually exclusive. Screens that read/write
 * tags want reader mode ON; the Emulate screen must turn it OFF so HCE can respond.
 */
object ReaderModeController {
    val enabled = MutableStateFlow(true)

    fun setEnabled(value: Boolean) { enabled.value = value }
}
