package com.tapvault.data.model

/**
 * What TapVault can realistically do with a given card on a stock Android phone.
 * This is surfaced as a badge on every card so the user is never misled.
 */
enum class CardCapability(val label: String, val blurb: String) {
    /** ISO-DEP / NDEF Type-4 — the phone can act as this tag via Host Card Emulation. */
    PHONE_EMULATE("Phone Emulate", "Phone can act as this tag (NDEF Type-4 / HCE)."),

    /** UID- or sector-based (e.g. MIFARE Classic) — can be written onto a blank/magic tag. */
    CLONE_TO_TAG("Clone to Tag", "Write onto a blank 13.56 MHz tag. UID can't be emulated on the phone."),

    /** Encrypted with unknown keys, or otherwise not reproducible. Read & store only. */
    READ_ONLY("Read Only", "Stored for reference. Keys unknown or card not reproducible.");
}
