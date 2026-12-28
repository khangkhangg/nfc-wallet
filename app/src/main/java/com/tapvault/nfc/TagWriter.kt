package com.tapvault.nfc

import android.nfc.NdefMessage
import android.nfc.Tag
import android.nfc.tech.MifareClassic
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import com.tapvault.data.model.CardDump
import com.tapvault.data.model.DumpKind
import com.tapvault.data.model.MifareBlock

object TagWriter {

    sealed interface WriteResult {
        data class Success(val message: String) : WriteResult
        data class Error(val message: String) : WriteResult
    }

    /**
     * Writes a saved dump onto a target tag.
     * @param cloneUid for MIFARE Classic, also write block 0 (the UID). Requires a
     *   "magic" tag (Gen1a or Gen2/CUID); normal tags have a locked UID.
     */
    fun write(
        tag: Tag,
        dump: CardDump,
        cloneUid: Boolean = false,
        onProgress: (Int, Int) -> Unit = { _, _ -> }
    ): WriteResult = when (dump.kind) {
        DumpKind.NDEF -> writeNdef(tag, dump, onProgress)
        DumpKind.MIFARE_CLASSIC ->
            if (cloneUid) writeMifareFull(tag, dump, onProgress)
            else writeMifareData(tag, dump, onProgress)
        DumpKind.RAW -> WriteResult.Error("This card type can't be written from a phone.")
    }

    // ---------------- NDEF ----------------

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
                    return WriteResult.Error("Message too large for this tag (${ndef.maxSize} bytes).")
                ndef.writeNdefMessage(message)
                onProgress(1, 1)
                // verify-after-write: read the message back and compare bytes
                val readBack = runCatching { ndef.ndefMessage }.getOrNull()
                val ok = readBack?.toByteArray()?.contentEquals(message.toByteArray()) == true
                if (ok) WriteResult.Success("NDEF written and verified (${message.toByteArray().size} bytes).")
                else WriteResult.Success("NDEF written. Couldn't read it back to verify — test the tag.")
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
                WriteResult.Success("Blank tag formatted and NDEF written.")
            } catch (e: Exception) {
                WriteResult.Error(e.message ?: "Could not format target tag.")
            } finally {
                runCatching { fmt.close() }
            }
        }

        return WriteResult.Error("Target tag doesn't support NDEF.")
    }

    // ---------------- MIFARE Classic: data only ----------------

    private fun writeMifareData(tag: Tag, dump: CardDump, onProgress: (Int, Int) -> Unit): WriteResult {
        val mc = MifareClassic.get(tag) ?: return WriteResult.Error("Target isn't a MIFARE Classic tag.")
        val writable = dump.mifare.filter { !isTrailer(it) && !isBlock0(it) }
        if (writable.isEmpty()) return WriteResult.Error("No writable data blocks in this dump.")

        return try {
            mc.connect()
            var done = 0
            for (b in writable) {
                if (!authSector(mc, b.sector)) continue
                runCatching { mc.writeBlock(mc.sectorToBlock(b.sector) + b.block, HexUtils.fromHex(b.dataHex)) }
                    .onSuccess { done++ }
                onProgress(done, writable.size)
            }
            if (done == 0) return WriteResult.Error("Couldn't authenticate the target tag (unknown keys).")
            val (match, total) = verify(mc, writable)
            WriteResult.Success("Data cloned: $done blocks written, verified $match/$total. (UID not changed.)")
        } catch (e: Exception) {
            WriteResult.Error(e.message ?: "MIFARE write failed.")
        } finally {
            runCatching { mc.close() }
        }
    }

    // ---------------- MIFARE Classic: full clone incl. UID (magic tags) ----------------

    private fun writeMifareFull(tag: Tag, dump: CardDump, onProgress: (Int, Int) -> Unit): WriteResult {
        val mc = MifareClassic.get(tag) ?: return WriteResult.Error("Target isn't a MIFARE Classic tag.")
        val block0 = dump.mifare.firstOrNull { isBlock0(it) }
            ?: return WriteResult.Error("No block 0 (UID) in this dump — re-read the source card.")
        val dataBlocks = dump.mifare.filter { !isTrailer(it) && !isBlock0(it) }
        val total = 1 + dataBlocks.size

        return try {
            mc.connect()
            // Gen1a "Chinese magic" tags accept a backdoor unlock; Gen2/CUID accept a
            // direct block-0 write after normal auth. Try Gen1a first, then Gen2.
            val gen1a = tryGen1aUnlock(mc)
            val uidWritten = writeBlock0(mc, HexUtils.fromHex(block0.dataHex), gen1a)
            if (!uidWritten) {
                return WriteResult.Error(
                    "This tag's UID is locked — it isn't a magic (Gen1a/Gen2) tag. " +
                        "Use a UID-writable magic MIFARE tag to clone the UID."
                )
            }
            var done = 1
            onProgress(done, total)
            for (b in dataBlocks) {
                if (!authSector(mc, b.sector)) continue
                runCatching { mc.writeBlock(mc.sectorToBlock(b.sector) + b.block, HexUtils.fromHex(b.dataHex)) }
                    .onSuccess { done++ }
                onProgress(done, total)
            }
            val (match, vtotal) = verify(mc, listOf(block0) + dataBlocks)
            val magic = if (gen1a) "Gen1a" else "Gen2/CUID"
            WriteResult.Success("Full clone done on $magic tag — UID written, verified $match/$vtotal blocks.")
        } catch (e: Exception) {
            WriteResult.Error(e.message ?: "Full clone failed.")
        } finally {
            runCatching { mc.close() }
        }
    }

    /** Gen1a backdoor: wake (0x40) + unlock (0x43). Best-effort — not all readers can send these. */
    private fun tryGen1aUnlock(mc: MifareClassic): Boolean = runCatching {
        mc.transceive(byteArrayOf(0x40))
        mc.transceive(byteArrayOf(0x43))
        true
    }.getOrDefault(false)

    private fun writeBlock0(mc: MifareClassic, data: ByteArray, gen1a: Boolean): Boolean {
        if (gen1a) {
            val ok = runCatching {
                mc.transceive(byteArrayOf(0xA0.toByte(), 0x00)) // write block 0
                mc.transceive(data)
                true
            }.getOrDefault(false)
            if (ok) return true
        }
        // Gen2/CUID: block 0 is directly writable after a normal sector-0 auth.
        return KeyDictionary.KEYS.any { key ->
            runCatching {
                mc.authenticateSectorWithKeyA(0, key) && run { mc.writeBlock(0, data); true }
            }.getOrDefault(false)
        }
    }

    // ---------------- helpers ----------------

    private fun authSector(mc: MifareClassic, sector: Int): Boolean =
        KeyDictionary.KEYS.any {
            runCatching { mc.authenticateSectorWithKeyA(sector, it) }.getOrDefault(false) ||
                runCatching { mc.authenticateSectorWithKeyB(sector, it) }.getOrDefault(false)
        }

    /** Re-reads each block and compares to the source. Sector trailers are skipped
     *  because key A always reads back as zeros, which would be a false mismatch. */
    private fun verify(mc: MifareClassic, blocks: List<MifareBlock>): Pair<Int, Int> {
        var match = 0; var total = 0
        for (b in blocks) {
            if (isTrailer(b)) continue
            if (!authSector(mc, b.sector)) continue
            val read = runCatching { mc.readBlock(mc.sectorToBlock(b.sector) + b.block) }.getOrNull() ?: continue
            total++
            if (HexUtils.toHex(read).equals(b.dataHex, ignoreCase = true)) match++
        }
        return match to total
    }

    private fun isBlock0(b: MifareBlock) = b.sector == 0 && b.block == 0
    private fun isTrailer(b: MifareBlock) = b.block == lastBlockIndex(b.sector)
    private fun lastBlockIndex(sector: Int): Int = if (sector < 32) 3 else 15
}
