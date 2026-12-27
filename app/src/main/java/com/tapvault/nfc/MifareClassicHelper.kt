package com.tapvault.nfc

import android.nfc.Tag
import android.nfc.tech.MifareClassic
import com.tapvault.data.model.CardDump
import com.tapvault.data.model.DumpKind
import com.tapvault.data.model.MifareBlock

object MifareClassicHelper {

    fun sizeLabel(mc: MifareClassic): String = when (mc.type) {
        MifareClassic.TYPE_CLASSIC -> when (mc.size) {
            MifareClassic.SIZE_1K -> "MIFARE Classic 1K"
            MifareClassic.SIZE_2K -> "MIFARE Classic 2K"
            MifareClassic.SIZE_4K -> "MIFARE Classic 4K"
            MifareClassic.SIZE_MINI -> "MIFARE Mini"
            else -> "MIFARE Classic"
        }
        MifareClassic.TYPE_PLUS -> "MIFARE Plus"
        MifareClassic.TYPE_PRO -> "MIFARE Pro"
        else -> "MIFARE Classic"
    }

    /** Reads every sector it can authenticate against using the key dictionary. */
    fun dump(tag: Tag): CardDump? {
        val mc = MifareClassic.get(tag) ?: return null
        val blocks = mutableListOf<MifareBlock>()
        var recovered = 0
        try {
            mc.connect()
            val sectorCount = mc.sectorCount
            for (sector in 0 until sectorCount) {
                val key = KeyDictionary.KEYS.firstOrNull { k ->
                    runCatching { mc.authenticateSectorWithKeyA(sector, k) }.getOrDefault(false) ||
                        runCatching { mc.authenticateSectorWithKeyB(sector, k) }.getOrDefault(false)
                }
                if (key == null) continue
                recovered++
                val first = mc.sectorToBlock(sector)
                val count = mc.getBlockCountInSector(sector)
                for (b in 0 until count) {
                    val absolute = first + b
                    val data = runCatching { mc.readBlock(absolute) }.getOrNull() ?: continue
                    blocks.add(MifareBlock(sector, b, HexUtils.toHex(data), keyRecovered = true))
                }
            }
            return CardDump(
                kind = DumpKind.MIFARE_CLASSIC,
                techList = tag.techList.toList(),
                mifare = blocks,
                recoveredKeys = recovered,
                totalSectors = sectorCount
            )
        } catch (e: Exception) {
            return if (blocks.isEmpty()) null else CardDump(
                kind = DumpKind.MIFARE_CLASSIC,
                techList = tag.techList.toList(),
                mifare = blocks,
                recoveredKeys = recovered,
                totalSectors = mc.sectorCount
            )
        } finally {
            runCatching { mc.close() }
        }
    }
}
