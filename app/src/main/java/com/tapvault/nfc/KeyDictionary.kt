package com.tapvault.nfc

/**
 * Well-known MIFARE Classic keys. On a phone we can only read sectors whose keys are
 * either factory defaults or in this dictionary — unknown custom keys need a Proxmark3.
 * Extend this list with keys you legitimately own.
 */
object KeyDictionary {
    val KEYS: List<ByteArray> = listOf(
        "FFFFFFFFFFFF", // factory default
        "A0A1A2A3A4A5", // MAD / common
        "D3F7D3F7D3F7", // NDEF public
        "000000000000",
        "B0B1B2B3B4B5",
        "4D3A99C351DD",
        "1A982C7E459A",
        "AABBCCDDEEFF",
        "714C5C886E97",
        "587EE5F9350F",
        "A0478CC39091",
        "533CB6C723F6",
        "8FD0A4F256E9"
    ).map { HexUtils.fromHex(it) }
}
