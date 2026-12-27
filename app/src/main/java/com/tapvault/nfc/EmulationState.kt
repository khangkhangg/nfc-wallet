package com.tapvault.nfc

/**
 * Shared holder for the NDEF message the [HceService] should serve. The Emulate screen
 * sets this before the user taps the phone to a reader, and clears it afterwards.
 */
object EmulationState {
    @Volatile
    var ndefBytes: ByteArray? = null

    @Volatile
    var activeCardName: String? = null

    fun activate(ndef: ByteArray, name: String) {
        ndefBytes = ndef
        activeCardName = name
    }

    fun clear() {
        ndefBytes = null
        activeCardName = null
    }
}
