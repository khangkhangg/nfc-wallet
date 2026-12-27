package com.tapvault.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontFamily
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
import com.tapvault.ui.components.PrimaryButton
import com.tapvault.ui.theme.Tv
import com.tapvault.ui.vm.VaultViewModel

@Composable
fun EmulateScreen(vaultVm: VaultViewModel, onScan: () -> Unit = {}) {
    val cards by vaultVm.cards.collectAsState()
    // List every emulate-capable card. A Phone-Emulate card whose NDEF message
    // wasn't captured on read still belongs here — we surface it and prompt a
    // re-scan rather than hiding it (which looks like a lost card).
    val emulatable = cards.filter { it.capability == CardCapability.PHONE_EMULATE }
    var selected by remember { mutableStateOf<Card?>(null) }

    // Drop the selection if the chosen card disappears (deleted, list refreshed).
    LaunchedEffect(emulatable) {
        val cur = selected
        if (cur != null && emulatable.none { it.id == cur.id }) selected = null
    }

    // HCE needs the radio; turn reader mode off while here and restore on exit.
    DisposableEffect(Unit) {
        ReaderModeController.setEnabled(false)
        onDispose {
            EmulationState.clear()
            ReaderModeController.setEnabled(true)
        }
    }
    // Only broadcast when the selected card actually has NDEF data; otherwise clear.
    DisposableEffect(selected) {
        val c = selected
        val ndef = c?.dump?.ndefHex
        if (c != null && ndef != null) EmulationState.activate(HexUtils.fromHex(ndef), c.name)
        else EmulationState.clear()
        onDispose { }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(10.dp))
        Text("Emulate", color = Tv.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Broadcast a saved tag over NFC", color = Tv.TextFaint, fontSize = 11.sp)
        Spacer(Modifier.height(14.dp))

        if (emulatable.isEmpty()) {
            EmptyEmulate(onScan)
            return
        }

        val active = selected
        val emulating = active != null && active.dump.ndefHex != null

        // --- Broadcast hero -------------------------------------------------
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Broadcast(active = active, emulating = emulating)
        }

        // Selected a card that has no NDEF data yet — offer a real re-scan.
        if (active != null && active.dump.ndefHex == null) {
            PrimaryButton("Re-scan this card", Icons.Filled.Refresh, Modifier.fillMaxWidth(), onScan)
            Spacer(Modifier.height(14.dp))
        }

        // --- Card selector --------------------------------------------------
        Text(
            "TAP A CARD TO EMULATE",
            color = Tv.TextFaint, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp, modifier = Modifier.padding(bottom = 10.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(emulatable, key = { it.id }) { c ->
                CardChip(c, selected = c.id == active?.id) {
                    selected = if (active?.id == c.id) null else c
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        // --- Caveat ---------------------------------------------------------
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.Info, null, tint = Tv.TextDim, modifier = Modifier.size(15.dp))
                Spacer(Modifier.size(10.dp))
                Text(
                    "Works with ISO-DEP / NDEF readers only. A card's UID can't be emulated — UID-gated doors need a cloned tag instead.",
                    color = Tv.TextDim, fontSize = 11.5.sp
                )
            }
        }
        Spacer(Modifier.height(100.dp))
    }
}

/**
 * The central broadcast visual. Three states:
 *  - emulating: cyan signal rings pulse out of the disc.
 *  - selected but no NDEF data: amber prompt to re-scan, no rings.
 *  - nothing selected: a quiet, faint disc.
 */
@Composable
private fun Broadcast(active: Card?, emulating: Boolean) {
    val t = rememberInfiniteTransition(label = "beam")
    val p1 by t.animateFloat(0.85f, 1.9f, infiniteRepeatable(tween(2200), RepeatMode.Restart), label = "p1")
    val a1 by t.animateFloat(0.45f, 0f, infiniteRepeatable(tween(2200), RepeatMode.Restart), label = "a1")
    val p2 by t.animateFloat(0.85f, 1.9f, infiniteRepeatable(tween(2200, delayMillis = 1100), RepeatMode.Restart), label = "p2")
    val a2 by t.animateFloat(0.45f, 0f, infiniteRepeatable(tween(2200, delayMillis = 1100), RepeatMode.Restart), label = "a2")

    val needsRescan = active != null && !emulating

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(210.dp)) {
            if (emulating) {
                Box(Modifier.size(150.dp).scale(p1).alpha(a1).clip(CircleShape).border(2.dp, Tv.Signal, CircleShape))
                Box(Modifier.size(150.dp).scale(p2).alpha(a2).clip(CircleShape).border(2.dp, Tv.Signal, CircleShape))
            }
            Box(
                Modifier.size(132.dp).clip(CircleShape)
                    .background(Tv.Surface)
                    .border(
                        BorderStroke(
                            1.dp,
                            when {
                                emulating -> Tv.Signal.copy(alpha = 0.6f)
                                needsRescan -> Tv.Warn.copy(alpha = 0.6f)
                                else -> Tv.Stroke
                            }
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (needsRescan) Icons.Filled.Refresh else Icons.Filled.Contactless,
                    null,
                    tint = when {
                        emulating -> Tv.Signal
                        needsRescan -> Tv.Warn
                        else -> Tv.TextFaint
                    },
                    modifier = Modifier.size(54.dp)
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            when {
                emulating -> "Hold your phone to the reader"
                needsRescan -> "No NDEF data to emulate"
                else -> "Select a card to start"
            },
            color = Tv.Text, fontSize = 16.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            when {
                emulating -> "Broadcasting as “${active!!.name}”"
                needsRescan -> "Re-scan “${active!!.name}” to capture its tag data"
                else -> "The phone will act as the tag you pick"
            },
            color = when {
                emulating -> Tv.Signal
                needsRescan -> Tv.Warn
                else -> Tv.TextFaint
            },
            fontSize = 12.sp,
            fontWeight = if (emulating || needsRescan) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}

/** A compact selectable card in the emulate tray. */
@Composable
private fun CardChip(card: Card, selected: Boolean, onClick: () -> Unit) {
    val hasNdef = card.dump.ndefHex != null
    val border = if (selected) BorderStroke(2.dp, Tv.Signal) else BorderStroke(1.dp, Tv.Stroke)
    Row(
        Modifier
            .width(170.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Tv.SurfaceStrong else Tv.Surface)
            .border(border, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(width = 3.dp, height = 26.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(card.color.accent)
        )
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                card.name, color = Tv.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            if (hasNdef) {
                Text(card.uid, color = Tv.TextFaint, fontSize = 10.sp, fontFamily = FontFamily.Monospace, maxLines = 1)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Refresh, null, tint = Tv.Warn, modifier = Modifier.size(11.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Needs re-scan", color = Tv.Warn, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
        if (selected && hasNdef) {
            Spacer(Modifier.size(8.dp))
            Box(Modifier.size(8.dp).clip(CircleShape).background(Tv.Signal))
        }
    }
}

@Composable
private fun EmptyEmulate(onScan: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 90.dp)
        ) {
            Box(
                Modifier.size(104.dp).clip(CircleShape).background(Tv.Surface)
                    .border(BorderStroke(1.dp, Tv.Stroke), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Contactless, null, tint = Tv.TextFaint, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text("Nothing to emulate yet", color = Tv.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Only NDEF Type-4 cards can be broadcast by the phone. Scan one and it'll show up here.",
                color = Tv.TextDim, fontSize = 13.sp, textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 26.dp)
            )
            Spacer(Modifier.height(20.dp))
            PrimaryButton("Scan a card", onClick = onScan, modifier = Modifier.padding(horizontal = 36.dp))
        }
    }
}
