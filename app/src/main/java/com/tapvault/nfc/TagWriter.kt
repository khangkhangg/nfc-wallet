package com.tapvault.nfc

import android.nfc.NdefMessage
import android.nfc.Tag
import android.nfc.tech.MifareClassic
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import com.tapvault.data.model.CardDump
import com.tapvault.data.model.DumpKind

object TagWriter {

    sealed interface WriteResult {
        data object Success : WriteResult
        data class Error(val message: String) : WriteResult
    }

    /** Writes a saved dump onto a target tag, reporting progress as (done, total). */
    fun write(tag: Tag, dump: CardDump, onProgress: (Int, Int) -> Unit = { _, _ -> }): WriteResult =
        when (dump.kind) {
            DumpKind.NDEF -> writeNdef(tag, dump, onProgress)
            DumpKind.MIFARE_CLASSIC -> writeMifare(tag, dump, onProgress)
            DumpKind.RAW -> WriteResult.Error("This card type can't be written from a phone.")
        }

    private fun writeNdef(tag: Tag, dump: CardDump, onProgress: (Int, Int) -> Unit): WriteResult {
        val hex = dump.ndefHex ?: return WriteResult.Error("No NDEF data stored on this card.")
        val message = runCatching { NdefMessage(HexUtils.fromHex(hex)) }.getOrNull()
            ?: return WriteResult.Error("Stored NDEF data is corrupt.")
        onProgress(0, 1)

        Ndef.get(tag)?.let { ndef ->
            return try {
                ndef.connect()
                if (!ndef.isWritable) return WriteResult.Error("Target tag is read-only.")
                if (ndef.maxSize < message.toByteArray().size)
                    return WriteResult.Error("Message too large for this tag.")
                ndef.writeNdefMessage(message)
                onProgress(1, 1)
                WriteResult.Success
            } catch (e: Exception) {
                WriteResult.Error(e.message ?: "NDEF write failed.")
            } finally {
                runCatching { ndef.close() }
            }
        }

        NdefFormatable.get(tag)?.let { fmt ->
            return try {
                fmt.connect()
                fmt.format(message)
                onProgress(1, 1)
                WriteResult.Success
            } catch (e: Exception) {
                WriteResult.Error(e.message ?: "Could not format target tag.")
            } finally {
                runCatching { fmt.close() }
            }
        }

        return WriteResult.Error("Target tag doesn't support NDEF.")
    }

    private fun writeMifare(tag: Tag, dump: CardDump, onProgress: (Int, Int) -> Unit): WriteResult {
        val mc = MifareClassic.get(tag)
            ?: return WriteResult.Error("Target isn't a MIFARE Classic tag.")
        // Only data blocks are written. Sector trailers (keys/access bits) and the
        // manufacturer block 0 are skipped so we never brick the destination tag.
        val writable = dump.mifare.filter { b ->
            val isTrailer = b.block == lastBlockIndex(b.sector)
            val isManufacturer = b.sector == 0 && b.block == 0
            !isTrailer && !isManufacturer
        }
        if (writable.isEmpty()) return WriteResult.Error("No writable data blocks in this dump.")

        return try {
            mc.connect()
            var done = 0
            for (b in writable) {
                val key = KeyDictionary.KEYS.firstOrNull {
                    runCatching { mc.authenticateSectorWithKeyA(b.sector, it) }.getOrDefault(false)
                } ?: continue
                val absolute = mc.sectorToBlock(b.sector) + b.block
                mc.writeBlock(absolute, HexUtils.fromHex(b.dataHex))
                onProgress(++done, writable.size)
            }
            if (done == 0) WriteResult.Error("Could not authenticate the target tag (unknown keys).")
            else WriteResult.Success
        } catch (e: Exception) {
            WriteResult.Error(e.message ?: "MIFARE write failed.")
        } finally {
            runCatching { mc.close() }
        }
    }

    // Sector 0..31 have 4 blocks (trailer = index 3); sectors 32..39 (4K) have 16 (trailer = 15).
    private fun lastBlockIndex(sector: Int): Int = if (sector < 32) 3 else 15
}
