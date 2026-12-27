package com.tapvault.nfc

import android.nfc.Tag
import android.nfc.tech.MifareClassic
import android.nfc.tech.Ndef
import android.nfc.tech.NfcA
import com.tapvault.data.model.Card
import com.tapvault.data.model.CardCapability
import com.tapvault.data.model.CardColor
import com.tapvault.data.model.CardDump
import com.tapvault.data.model.DumpKind

/** Turns a raw [Tag] into a [Card] draft (id = 0, not yet saved). */
object NfcReader {

    fun read(tag: Tag): Card {
        val uid = HexUtils.toHex(tag.id, spaced = true)
        val techs = tag.techList.toList()
        val nfca = runCatching { NfcA.get(tag) }.getOrNull()
        val atqa = nfca?.atqa?.let { HexUtils.toHex(it) }
        val sak = nfca?.sak?.let { String.format("%02X", it) }

        // 1) NDEF — emulatable via HCE and writable to blank tags.
        if (techs.any { it.endsWith(".Ndef") || it.endsWith(".NdefFormatable") }) {
            val dump = readNdef(tag, techs)
            return draft(uid, ndefLabel(sak), atqa, sak, CardCapability.PHONE_EMULATE, dump, CardColor.MINT)
        }

        // 2) MIFARE Classic — clone to a blank/magic tag.
        if (techs.any { it.endsWith(".MifareClassic") }) {
            val dump = MifareClassicHelper.dump(tag) ?: raw(techs)
            val label = runCatching { MifareClassic.get(tag)?.let { MifareClassicHelper.sizeLabel(it) } }
                .getOrNull() ?: "MIFARE Classic"
            return draft(uid, label, atqa, sak, CardCapability.CLONE_TO_TAG, dump, CardColor.DOOR)
        }

        // 3) Everything else — stored for reference only.
        return draft(uid, fallbackLabel(techs, sak), atqa, sak, CardCapability.READ_ONLY, raw(techs), CardColor.VIOLET)
    }

    private fun readNdef(tag: Tag, techs: List<String>): CardDump {
        val ndef = runCatching { Ndef.get(tag) }.getOrNull()
        val msg = ndef?.cachedNdefMessage ?: runCatching {
            ndef?.connect(); ndef?.ndefMessage
        }.getOrNull()
        runCatching { ndef?.close() }
        // An NDEF-capable tag with no message (blank/freshly-formatted) is still a valid,
        // HCE-emulatable NDEF card — serve an empty NDEF message rather than storing null,
        // which would wrongly flag the card as "needs re-scan".
        val hex = msg?.toByteArray()?.let { HexUtils.toHex(it) }
            ?: HexUtils.toHex(EMPTY_NDEF_MESSAGE)
        return CardDump(kind = DumpKind.NDEF, techList = techs, ndefHex = hex)
    }

    /** A single empty NDEF record (TNF_EMPTY): MB|ME|SR flags, 0-length type, 0-length payload. */
    private val EMPTY_NDEF_MESSAGE = byteArrayOf(0xD0.toByte(), 0x00, 0x00)

    private fun ndefLabel(sak: String?): String = when (sak) {
        "00" -> "NTAG / Ultralight (NDEF)"
        else -> "NDEF Type-4"
    }

    private fun fallbackLabel(techs: List<String>, sak: String?): String = when {
        techs.any { it.endsWith(".IsoDep") } && sak == "20" -> "DESFire / ISO-DEP"
        techs.any { it.endsWith(".IsoDep") } -> "ISO-DEP (ISO 14443-4)"
        techs.any { it.endsWith(".MifareUltralight") } -> "MIFARE Ultralight"
        techs.any { it.endsWith(".NfcB") } -> "ISO 14443-B"
        techs.any { it.endsWith(".NfcF") } -> "FeliCa (NFC-F)"
        else -> "Unknown 13.56 MHz"
    }

    private fun raw(techs: List<String>) = CardDump(kind = DumpKind.RAW, techList = techs)

    private fun draft(
        uid: String, type: String, atqa: String?, sak: String?,
        capability: CardCapability, dump: CardDump, color: CardColor
    ) = Card(
        name = type.substringBefore(" ("),
        techType = type,
        uid = uid,
        atqa = atqa,
        sak = sak,
        capability = capability,
        color = color,
        dump = dump
    )
}
