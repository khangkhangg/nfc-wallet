package com.tapvault.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapvault.data.model.Card
import com.tapvault.data.model.CardCapability
import com.tapvault.nfc.EmulationState
import com.tapvault.nfc.HexUtils
import com.tapvault.nfc.ReaderModeController
import com.tapvault.ui.components.GlassCard
import com.tapvault.ui.components.NfcCardFace
import com.tapvault.ui.theme.Tv
import com.tapvault.ui.vm.VaultViewModel

@Composable
fun EmulateScreen(vaultVm: VaultViewModel) {
    val cards by vaultVm.cards.collectAsState()
    val emulatable = cards.filter { it.capability == CardCapability.PHONE_EMULATE && it.dump.ndefHex != null }
    var selected by remember { mutableStateOf<Card?>(null) }

    // HCE needs the radio; turn reader mode off while here and restore on exit.
    DisposableEffect(Unit) {
        ReaderModeController.setEnabled(false)
        onDispose {
            EmulationState.clear()
            ReaderModeController.setEnabled(true)
        }
    }

    // Keep the emulator serving whatever is selected.
    DisposableEffect(selected) {
        selected?.let { c -> c.dump.ndefHex?.let { EmulationState.activate(HexUtils.fromHex(it), c.name) } }
            ?: EmulationState.clear()
        onDispose { }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(18.dp)) {
        Text("Emulate", color = Tv.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Host Card Emulation", color = Tv.TextFaint, fontSize = 11.sp)
        Spacer(Modifier.height(14.dp))

        if (emulatable.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Contactless, null, tint = Tv.TextFaint, modifier = Modifier.size(60.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No emulatable cards yet", color = Tv.Text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Only NDEF Type-4 cards can be emulated by the phone. Scan one to add it here.",
                        color = Tv.TextDim, fontSize = 13.sp, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
            return
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(emulatable, key = { it.id }) { c ->
                Box(
                    Modifier
                        .width(220.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                        .let { if (c == selected) it.border(2.dp, Tv.Accent2, androidx.compose.foundation.shape.RoundedCornerShape(18.dp)) else it }
                        .clickable { selected = c }
                ) {
                    NfcCardFace(card = c)
                }
            }
        }

        val active = selected
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(
                Modifier.size(150.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Tv.Ok.copy(alpha = 0.3f), Tv.Accent.copy(alpha = 0.25f))))
                    .border(1.dp, Tv.Stroke, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Contactless, null, tint = if (active != null) Tv.Ok else Tv.TextFaint, modifier = Modifier.size(56.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(
                if (active != null) "Ready — tap to reader" else "Select a card above",
                color = Tv.Text, fontSize = 15.sp, fontWeight = FontWeight.Bold
            )
            Text(
                if (active != null) "Phone is acting as “${active.name}”" else "",
                color = Tv.TextDim, fontSize = 11.sp
            )
            Spacer(Modifier.height(18.dp))
            GlassCard(fill = Tv.Warn.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Info, null, tint = Tv.Warn, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(10.dp))
                    Text(
                        "Works for ISO-DEP / NDEF readers only. UID-gated doors can't be emulated — clone those to a tag instead.",
                        color = Tv.TextDim, fontSize = 11.5.sp
                    )
                }
            }
            Spacer(Modifier.height(120.dp))
        }
    }
}
