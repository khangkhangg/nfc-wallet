package com.tapvault.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * NFCVault palette — monochrome first.
 *
 * The app is deliberately black and white. Colour is reserved for meaning:
 * the three capability states (emulate / clone / read-only) and the status
 * signals that share them. Everything structural is a neutral grey.
 */
object Tv {
    // Base surfaces — neutral near-black, no blue tint.
    val Bg = Color(0xFF0A0A0B)
    val BgElevated = Color(0xFF151517)

    // Flat card / control fills, stacked by elevation.
    val Surface = Color(0xFF141416)
    val SurfaceStrong = Color(0xFF1C1C1F)

    // Back-compat aliases: existing screens pass these as fills.
    val Glass = Surface
    val GlassStrong = SurfaceStrong

    // Hairline strokes — white at low alpha so they sit on any surface.
    val Stroke = Color(0x1FFFFFFF)      // ~12%
    val StrokeSoft = Color(0x12FFFFFF)  // ~7%

    // Type — neutral greys, high contrast at the top of the scale.
    val Text = Color(0xFFFAFAFA)
    val TextDim = Color(0xFFA1A1A6)
    val TextFaint = Color(0xFF6B6B70)

    // The "accent" is white. Accent2 is a hair of silver so gradients read
    // as a brushed-metal sheen rather than a flat fill.
    val Accent = Color(0xFFFAFAFA)
    val Accent2 = Color(0xFFCFCFD4)

    // Meaning-carrying colour. These three map 1:1 to card capabilities and
    // to the status signals (NFC on/off, success/failure) that reuse them.
    val Ok = Color(0xFF46D98A)    // emulate — go
    val Warn = Color(0xFFE6B23C)  // clone — caution
    val Bad = Color(0xFFF06A6A)   // read-only / error — stop

    // A single interactive highlight — a "live NFC signal" cyan. Used only on
    // active / selected controls (current tab, a selection, a scan in progress,
    // an enabled toggle), never as decoration. This is the one brand accent.
    val Signal = Color(0xFF30B9D1)
}
