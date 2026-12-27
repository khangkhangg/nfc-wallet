package com.tapvault.data.model

import org.json.JSONArray
import org.json.JSONObject

enum class DumpKind { NDEF, MIFARE_CLASSIC, RAW }

/** One block of a MIFARE Classic dump. */
data class MifareBlock(
    val sector: Int,
    val block: Int,
    val dataHex: String,
    val keyRecovered: Boolean = false
)

/**
 * The reproducible contents of a card.
 *  - NDEF cards store the full message bytes (used by HCE and tag-writing).
 *  - MIFARE Classic cards store per-block data plus which sector keys were recovered.
 */
data class CardDump(
    val kind: DumpKind,
    val techList: List<String> = emptyList(),
    val ndefHex: String? = null,
    val mifare: List<MifareBlock> = emptyList(),
    val recoveredKeys: Int = 0,
    val totalSectors: Int = 0
) {
    fun toJson(): String = JSONObject().apply {
        put("kind", kind.name)
        put("techList", JSONArray(techList))
        ndefHex?.let { put("ndefHex", it) }
        put("recoveredKeys", recoveredKeys)
        put("totalSectors", totalSectors)
        put("mifare", JSONArray().apply {
            mifare.forEach { b ->
                put(JSONObject().apply {
                    put("s", b.sector); put("b", b.block)
                    put("d", b.dataHex); put("k", b.keyRecovered)
                })
            }
        })
    }.toString()

    companion object {
        fun fromJson(json: String): CardDump {
            val o = JSONObject(json)
            val tech = o.optJSONArray("techList")?.let { arr ->
                List(arr.length()) { arr.getString(it) }
            } ?: emptyList()
            val blocks = o.optJSONArray("mifare")?.let { arr ->
                List(arr.length()) {
                    val b = arr.getJSONObject(it)
                    MifareBlock(b.getInt("s"), b.getInt("b"), b.getString("d"), b.optBoolean("k"))
                }
            } ?: emptyList()
            return CardDump(
                kind = DumpKind.valueOf(o.getString("kind")),
                techList = tech,
                ndefHex = o.optString("ndefHex").ifBlank { null },
                mifare = blocks,
                recoveredKeys = o.optInt("recoveredKeys"),
                totalSectors = o.optInt("totalSectors")
            )
        }
    }
}
