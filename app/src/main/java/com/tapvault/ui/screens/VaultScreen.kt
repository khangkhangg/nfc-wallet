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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapvault.ui.components.GlassCard
import com.tapvault.ui.components.GlassIconButton
import com.tapvault.ui.components.NfcCardFace
import com.tapvault.ui.components.PrimaryButton
import com.tapvault.ui.theme.Tv
import com.tapvault.ui.vm.VaultViewModel

@Composable
fun VaultScreen(
    vaultVm: VaultViewModel,
    nfcEnabled: Boolean,
    onOpenCard: (Long) -> Unit,
    onScan: () -> Unit
) {
    val cards by vaultVm.cards.collectAsState()

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("My Vault", color = Tv.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${cards.size} cards · on device · encrypted",
                    color = Tv.TextFaint, fontSize = 11.sp
                )
            }
            GlassIconButton(Icons.Filled.Search, "Search") { }
        }
        Spacer(Modifier.height(14.dp))

        if (!nfcEnabled) NfcWarning()

        if (cards.isEmpty()) {
            EmptyVault(onScan)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 120.dp, top = 4.dp)
            ) {
                items(cards, key = { it.id }) { card ->
                    NfcCardFace(card = card, onClick = { onOpenCard(card.id) })
                }
            }
        }
    }
}

@Composable
private fun NfcWarning() {
    GlassCard(
        fill = Tv.Warn.copy(alpha = 0.12f),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Nfc, null, tint = Tv.Warn, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(10.dp))
            Text(
                "NFC is off or unavailable. Turn it on in system settings to read and emulate.",
                color = Tv.TextDim, fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun EmptyVault(onScan: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 80.dp)) {
            Box(
                Modifier.size(96.dp).clip(CircleShape).padding(0.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Nfc, null, tint = Tv.Accent, modifier = Modifier.size(64.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text("Your vault is empty", color = Tv.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Tap the + button and hold a 13.56 MHz card to the back of your phone to read it.",
                color = Tv.TextDim, fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 24.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            PrimaryButton("Scan a card", onClick = onScan, modifier = Modifier.padding(horizontal = 40.dp))
        }
    }
}
