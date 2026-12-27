package com.tapvault.data.model

import androidx.compose.ui.graphics.Color

/**
 * A card's personal accent. Cards themselves are monochrome graphite; this is
 * the single restrained tint used for a card's edge marker and the colour
 * picker, so the user can still tell cards apart at a glance without the vault
 * turning into a rainbow. Tones are deliberately desaturated.
 *
 * Enum names are persisted (database + .vault backups) — do not rename them.
 */
enum class CardColor(val accent: Color) {
    DOOR(Color(0xFF5E8BD6)),    // steel blue
    WORK(Color(0xFFD98A5E)),    // clay
    GYM(Color(0xFF4FB39A)),     // sea green
    GARAGE(Color(0xFF9B7FD6)),  // muted violet
    MINT(Color(0xFF4FC2B0)),    // mint
    VIOLET(Color(0xFF8389D6));  // periwinkle

    companion object {
        /** Deterministic fallback color so new cards aren't all identical. */
        fun forIndex(i: Int): CardColor = entries[i.mod(entries.size)]
    }
}
