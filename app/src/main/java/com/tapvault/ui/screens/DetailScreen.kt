package com.tapvault.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapvault.data.model.Card
import com.tapvault.data.model.CardCapability
import com.tapvault.data.model.DumpKind
import com.tapvault.nfc.EmulationState
import com.tapvault.nfc.HexUtils
import com.tapvault.ui.components.CapabilityBadge
import com.tapvault.ui.components.GlassCard
import com.tapvault.ui.components.GlassIconButton
import com.tapvault.ui.components.NfcCardFace
import com.tapvault.ui.components.PrimaryButton
import com.tapvault.ui.theme.Tv
import com.tapvault.ui.vm.VaultViewModel

@Composable
fun DetailScreen(
    id: Long,
    vaultVm: VaultViewModel,
    onBack: () -> Unit,
    onClone: () -> Unit,
    onEmulate: () -> Unit
) {
    val cards by vaultVm.cards.collectAsState()
    val card = cards.firstOrNull { it.id == id }

    if (card == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Card not found.", color = Tv.TextDim)
        }
        return
    }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
            GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
            Spacer(Modifier.weight(1f))
            GlassIconButton(
                if (card.favorite) Icons.Filled.Star else Icons.Outlined.StarBorder, "Favorite"
            ) { vaultVm.toggleFavorite(card) }
            Spacer(Modifier.size(10.dp))
            GlassIconButton(Icons.Filled.Delete, "Delete") { vaultVm.delete(card); onBack() }
        }

        NfcCardFace(card = card)
        Spacer(Modifier.height(14.dp))

        Kv("Technology", card.dump.techList.lastOrNull()?.substringAfterLast('.') ?: "ISO 14443-A")
        card.atqa?.let { Kv("ATQA", it) }
        card.sak?.let { Kv("SAK", it) }
        Kv("UID", card.uid)

        Spacer(Modifier.height(8.dp))
        DumpPreview(card)
        Spacer(Modifier.height(16.dp))

        when (card.capability) {
            CardCapability.PHONE_EMULATE -> PrimaryButton(
                "Emulate on phone", Icons.Filled.Contactless, Modifier.fillMaxWidth()
            ) { startEmulation(card); onEmulate() }

            CardCapability.CLONE_TO_TAG -> PrimaryButton(
                "Clone to blank tag", Icons.Filled.ContentCopy, Modifier.fillMaxWidth(), onClone
            )

            CardCapability.READ_ONLY -> GlassCard(fill = Tv.Bad.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
                Text(card.capability.blurb, color = Tv.TextDim, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(120.dp))
    }
}

private fun startEmulation(card: Card) {
    card.dump.ndefHex?.let { EmulationState.activate(HexUtils.fromHex(it), card.name) }
}

@Composable
private fun Kv(key: String, value: String) {
    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(key, color = Tv.TextDim, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
            Text(
                value, color = Tv.Text, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun DumpPreview(card: Card) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        when (card.dump.kind) {
            DumpKind.MIFARE_CLASSIC -> {
                Row {
                    Text("Sector dump", color = Tv.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    CapabilityBadge(card.capability)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "${card.dump.recoveredKeys}/${card.dump.totalSectors} sectors read · ${card.dump.mifare.size} blocks",
                    color = Tv.TextFaint, fontSize = 11.sp
                )
                Spacer(Modifier.height(8.dp))
                card.dump.mifare.take(5).forEach { b ->
                    Text(
                        "S${b.sector} B${b.block}  ${b.dataHex}",
                        color = Tv.TextDim, fontSize = 10.sp, fontFamily = FontFamily.Monospace
                    )
                }
                if (card.dump.mifare.size > 5) Text("…", color = Tv.TextFaint, fontSize = 11.sp)
            }
            DumpKind.NDEF -> {
                Text("NDEF message", color = Tv.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                val bytes = card.dump.ndefHex?.let { HexUtils.fromHex(it).size } ?: 0
                Text("$bytes bytes · emulatable via HCE", color = Tv.TextFaint, fontSize = 11.sp)
            }
            DumpKind.RAW -> {
                Text("Raw tag", color = Tv.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(card.dump.techList.joinToString { it.substringAfterLast('.') }, color = Tv.TextFaint, fontSize = 11.sp)
            }
        }
    }
}
