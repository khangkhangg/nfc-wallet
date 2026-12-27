package com.tapvault.nfc

object HexUtils {
    private val HEX = "0123456789ABCDEF".toCharArray()

    fun toHex(bytes: ByteArray?, spaced: Boolean = false): String {
        if (bytes == null) return ""
        val sb = StringBuilder(bytes.size * 3)
        for ((i, b) in bytes.withIndex()) {
            val v = b.toInt() and 0xFF
            sb.append(HEX[v ushr 4]).append(HEX[v and 0x0F])
            if (spaced && i != bytes.lastIndex) sb.append(' ')
        }
        return sb.toString()
    }

    fun fromHex(s: String): ByteArray {
        val clean = s.replace(" ", "").replace("\n", "")
        require(clean.length % 2 == 0) { "Odd-length hex string" }
        return ByteArray(clean.length / 2) {
            clean.substring(it * 2, it * 2 + 2).toInt(16).toByte()
        }
    }
}
