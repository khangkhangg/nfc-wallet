package com.tapvault.nfc

import android.nfc.cardemulation.HostApduService
import android.os.Bundle

/**
 * Emulates an NFC Forum Type-4 tag by answering the standard APDU sequence a reader
 * sends: SELECT NDEF application → SELECT Capability Container → SELECT NDEF file →
 * READ BINARY. The NDEF message served comes from [EmulationState].
 *
 * This is the one form of card emulation a stock phone can genuinely do. It cannot
 * emulate a card's UID, so UID-gated access systems will not open from the phone.
 */
class HceService : HostApduService() {

    private enum class Selected { NONE, CC, NDEF }
    private var selected = Selected.NONE

    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        val cmd = commandApdu ?: return SW_FAIL
        val ndef = EmulationState.ndefBytes ?: return SW_FILE_NOT_FOUND

        return when {
            isSelectApp(cmd) -> { selected = Selected.NONE; SW_OK }
            isSelectFile(cmd, FILE_CC) -> { selected = Selected.CC; SW_OK }
            isSelectFile(cmd, FILE_NDEF) -> { selected = Selected.NDEF; SW_OK }
            cmd.size >= 5 && cmd[0].u() == 0x00 && cmd[1].u() == 0xB0 -> readBinary(cmd, ndef)
            else -> SW_FAIL
        }
    }

    override fun onDeactivated(reason: Int) {
        selected = Selected.NONE
    }

    private fun readBinary(cmd: ByteArray, ndef: ByteArray): ByteArray {
        val offset = (cmd[2].u() shl 8) or cmd[3].u()
        val le = cmd[4].u().let { if (it == 0) 256 else it }
        val file = when (selected) {
            Selected.CC -> capabilityContainer(ndef.size)
            Selected.NDEF -> ndefFile(ndef)
            Selected.NONE -> return SW_FILE_NOT_FOUND
        }
        if (offset > file.size) return SW_WRONG_PARAMS
        val end = minOf(offset + le, file.size)
        return file.copyOfRange(offset, end) + SW_OK
    }

    /** NDEF file = 2-byte length prefix (NLEN) followed by the message. */
    private fun ndefFile(ndef: ByteArray): ByteArray {
        val len = ndef.size
        return byteArrayOf((len ushr 8).toByte(), (len and 0xFF).toByte()) + ndef
    }

    /** Capability Container describing one NDEF file (0xE104) and its max size. */
    private fun capabilityContainer(ndefLen: Int): ByteArray {
        val maxFile = ndefLen + 2
        return byteArrayOf(
            0x00, 0x0F,             // CCLEN
            0x20,                   // mapping version 2.0
            0x00, 0x3B,             // max R-APDU data size
            0x00, 0x34,             // max C-APDU data size
            0x04, 0x06,             // NDEF-file control TLV: T=04, L=06
            0xE1.toByte(), 0x04,    // NDEF file id
            (maxFile ushr 8).toByte(), (maxFile and 0xFF).toByte(), // max NDEF file size
            0x00,                   // read access: granted
            0xFF.toByte()           // write access: denied (we emulate read-only)
        )
    }

    private fun isSelectApp(cmd: ByteArray): Boolean =
        cmd.size >= 12 && cmd[0].u() == 0x00 && cmd[1].u() == 0xA4 &&
            cmd[2].u() == 0x04 && cmd[3].u() == 0x00 &&
            cmd.copyOfRange(5, 12).contentEquals(NDEF_AID)

    private fun isSelectFile(cmd: ByteArray, fileId: ByteArray): Boolean =
        cmd.size >= 7 && cmd[0].u() == 0x00 && cmd[1].u() == 0xA4 &&
            cmd[2].u() == 0x00 && cmd[3].u() == 0x0C &&
            cmd[4].u() == 0x02 && cmd[5] == fileId[0] && cmd[6] == fileId[1]

    private fun Byte.u(): Int = this.toInt() and 0xFF

    companion object {
        private val NDEF_AID = byteArrayOf(0xD2.toByte(), 0x76, 0x00, 0x00, 0x85.toByte(), 0x01, 0x01)
        private val FILE_CC = byteArrayOf(0xE1.toByte(), 0x03)
        private val FILE_NDEF = byteArrayOf(0xE1.toByte(), 0x04)

        private val SW_OK = byteArrayOf(0x90.toByte(), 0x00)
        private val SW_FAIL = byteArrayOf(0x6F, 0x00)
        private val SW_FILE_NOT_FOUND = byteArrayOf(0x6A, 0x82.toByte())
        private val SW_WRONG_PARAMS = byteArrayOf(0x6A, 0x86.toByte())
    }
}
