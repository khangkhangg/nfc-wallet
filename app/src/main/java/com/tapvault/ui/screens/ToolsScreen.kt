package com.tapvault.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapvault.ui.components.GlassCard
import com.tapvault.ui.theme.Tv

@Composable
fun ToolsScreen(nfcEnabled: Boolean) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(18.dp).verticalScroll(rememberScrollState())
    ) {
        Text("Tools", color = Tv.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("NFC status & reference", color = Tv.TextFaint, fontSize = 11.sp)
        Spacer(Modifier.height(14.dp))

        GlassCard(fill = if (nfcEnabled) Tv.Ok.copy(alpha = 0.12f) else Tv.Bad.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Nfc, null, tint = if (nfcEnabled) Tv.Ok else Tv.Bad, modifier = Modifier.size(22.dp))
                Spacer(Modifier.size(12.dp))
                Column {
                    Text(if (nfcEnabled) "NFC ready" else "NFC off", color = Tv.Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (nfcEnabled) "13.56 MHz reader active" else "Enable NFC in system settings",
                        color = Tv.TextFaint, fontSize = 11.sp
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        InfoCard(
            "What NFCVault can do on a phone",
            listOf(
                "Read UID, NDEF and MIFARE Classic sectors (with known keys)",
                "Clone readable cards onto blank/magic 13.56 MHz tags",
                "Emulate NDEF Type-4 cards via Host Card Emulation"
            )
        )
        Spacer(Modifier.height(12.dp))
        InfoCard(
            "What it can't do (hardware limits)",
            listOf(
                "Read 125 kHz fobs (HID Prox, EM4100) — no LF radio in phones",
                "Emulate a card's UID — HCE can't spoof it, so UID-gated doors won't open from the phone",
                "Add cards to Google/Samsung Wallet — that's a closed secure element"
            )
        )
        Spacer(Modifier.height(120.dp))
    }
}

@Composable
private fun InfoCard(title: String, points: List<String>) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(title, color = Tv.Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        points.forEach { p ->
            Row(Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.CheckCircle, null, tint = Tv.Accent2, modifier = Modifier.size(15.dp))
                Spacer(Modifier.size(10.dp))
                Text(p, color = Tv.TextDim, fontSize = 12.5.sp)
            }
        }
    }
}
