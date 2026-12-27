package com.tapvault.data.model

/** Domain model for a saved card. */
data class Card(
    val id: Long = 0,
    val name: String,
    val techType: String,          // human label, e.g. "MIFARE Classic 1K"
    val uid: String,               // hex, space-separated, e.g. "04 A2 3F B1 7C"
    val atqa: String? = null,
    val sak: String? = null,
    val capability: CardCapability,
    val color: CardColor = CardColor.VIOLET,
    val favorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val dump: CardDump
)
