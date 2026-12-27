package com.tapvault.data

import com.tapvault.data.model.Card
import com.tapvault.data.model.CardCapability
import com.tapvault.data.model.CardColor
import com.tapvault.data.model.CardDump
import org.json.JSONArray
import org.json.JSONObject

/** Serializes the whole vault to/from JSON for encrypted export/import. */
object VaultBackup {

    fun export(cards: List<Card>): ByteArray {
        val root = JSONObject().apply {
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("cards", JSONArray().apply {
                cards.forEach { c ->
                    put(JSONObject().apply {
                        put("name", c.name)
                        put("techType", c.techType)
                        put("uid", c.uid)
                        c.atqa?.let { put("atqa", it) }
                        c.sak?.let { put("sak", it) }
                        put("capability", c.capability.name)
                        put("color", c.color.name)
                        put("favorite", c.favorite)
                        put("createdAt", c.createdAt)
                        put("dump", JSONObject(c.dump.toJson()))
                    })
                }
            })
        }
        return root.toString().toByteArray(Charsets.UTF_8)
    }

    /** Parses a backup into insertable cards (id = 0). Throws on malformed JSON. */
    fun import(bytes: ByteArray): List<Card> {
        val root = JSONObject(String(bytes, Charsets.UTF_8))
        val arr = root.getJSONArray("cards")
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Card(
                id = 0,
                name = o.getString("name"),
                techType = o.getString("techType"),
                uid = o.getString("uid"),
                atqa = o.optString("atqa").ifBlank { null },
                sak = o.optString("sak").ifBlank { null },
                capability = runCatching { CardCapability.valueOf(o.getString("capability")) }
                    .getOrDefault(CardCapability.READ_ONLY),
                color = runCatching { CardColor.valueOf(o.getString("color")) }
                    .getOrDefault(CardColor.VIOLET),
                favorite = o.optBoolean("favorite"),
                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                dump = CardDump.fromJson(o.getJSONObject("dump").toString())
            )
        }
    }
}
