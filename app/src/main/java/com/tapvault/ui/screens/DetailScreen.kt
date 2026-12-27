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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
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
import com.tapvault.ui.components.GhostButton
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

    DetailContent(
        card = card,
        onBack = onBack,
        onToggleFavorite = { vaultVm.toggleFavorite(card) },
        onDelete = { vaultVm.delete(card); onBack() },
        onClone = onClone,
        onEmulate = { startEmulation(card); onEmulate() }
    )
}

/**
 * Pure, ViewModel-free detail UI. Kept separate so it can be rendered in screenshot
 * tests (Paparazzi) and previews without a live vault.
 */
@Composable
fun DetailContent(
    card: Card,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onClone: () -> Unit,
    onEmulate: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
            GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
            Spacer(Modifier.weight(1f))
            GlassIconButton(
                if (card.favorite) Icons.Filled.Star else Icons.Outlined.StarBorder, "Favorite", onToggleFavorite
            )
            Spacer(Modifier.size(10.dp))
            GlassIconButton(Icons.Filled.Delete, "Delete", onDelete)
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

        BackupSection(card = card, onClone = onClone, onEmulate = onEmulate)
        Spacer(Modifier.height(120.dp))
    }
}

/**
 * The "what can I do with this card" section. Always shows a clear, labelled block so
 * the backup/clone action (or the honest reason there isn't one) is never hidden.
 */
@Composable
private fun BackupSection(card: Card, onClone: () -> Unit, onEmulate: () -> Unit) {
    Text("Back up this card", color = Tv.Text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    Text(
        when (card.capability) {
            CardCapability.PHONE_EMULATE ->
                "Carry a spare: write this card onto a blank NFC tag, or use your phone as the card."
            CardCapability.CLONE_TO_TAG ->
                "Write this card onto a blank 13.56 MHz tag you can carry as a spare."
            CardCapability.READ_ONLY -> "This card can't be copied to a backup."
        },
        color = Tv.TextDim, fontSize = 12.sp
    )
    Spacer(Modifier.height(12.dp))

    when (card.capability) {
        // NDEF cards can be written to a blank NDEF tag AND emulated by the phone.
        CardCapability.PHONE_EMULATE -> {
            PrimaryButton("Write to a blank tag", Icons.Filled.ContentCopy, Modifier.fillMaxWidth(), onClone)
            Spacer(Modifier.height(10.dp))
            GhostButton("Emulate on phone", Icons.Filled.Contactless, Modifier.fillMaxWidth(), onEmulate)
            Spacer(Modifier.height(10.dp))
            UidCaveat()
        }

        CardCapability.CLONE_TO_TAG -> {
            PrimaryButton("Write to a blank tag", Icons.Filled.ContentCopy, Modifier.fillMaxWidth(), onClone)
            Spacer(Modifier.height(10.dp))
            UidCaveat()
        }

        CardCapability.READ_ONLY -> GlassCard(fill = Tv.Bad.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.Lock, null, tint = Tv.Bad, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(10.dp))
                Column {
                    Text("Can't be backed up by a phone", color = Tv.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "This is an encrypted or protected card (e.g. DESFire, iCLASS, or a MIFARE Classic with unknown keys). Its secret keys never leave the card, so no phone can copy it to a blank tag. It's saved here for reference only.",
                        color = Tv.TextDim, fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/** Honest note: a copied tag gets a new UID, so UID-gated doors won't open from it. */
@Composable
private fun UidCaveat() {
    Row(verticalAlignment = Alignment.Top) {
        Icon(Icons.Filled.Info, null, tint = Tv.TextFaint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.size(8.dp))
        Text(
            "A copied tag has its own ID. It works where the reader checks the card's stored data, " +
                "but not where the door checks the card's fixed ID (UID) — a copy can't change its ID.",
            color = Tv.TextFaint, fontSize = 11.sp
        )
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
