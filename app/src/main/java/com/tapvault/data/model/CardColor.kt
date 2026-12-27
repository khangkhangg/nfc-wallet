package com.tapvault.data.model

import androidx.compose.ui.graphics.Color

/** The gradient identities used on card faces, matching the TapVault mockup. */
enum class CardColor(val start: Color, val end: Color) {
    DOOR(Color(0xFF6A5CFF), Color(0xFF2D9BFF)),
    WORK(Color(0xFFFF5C8A), Color(0xFFFF9D5C)),
    GYM(Color(0xFF14D6B4), Color(0xFF2D9BFF)),
    GARAGE(Color(0xFF8B5CFF), Color(0xFFFF5CC8)),
    MINT(Color(0xFF35E6D0), Color(0xFF2D9BFF)),
    VIOLET(Color(0xFF7C8BFF), Color(0xFF9D5CFF));

    companion object {
        /** Deterministic fallback color so new cards aren't all identical. */
        fun forIndex(i: Int): CardColor = entries[i.mod(entries.size)]
    }
}
