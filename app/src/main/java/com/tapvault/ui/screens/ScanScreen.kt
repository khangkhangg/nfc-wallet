package com.tapvault.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tapvault.data.model.CardColor
import com.tapvault.nfc.ReaderModeController
import com.tapvault.nfc.TagEvents
import com.tapvault.ui.components.GlassCard
import com.tapvault.ui.components.GlassIconButton
import com.tapvault.ui.components.NfcCardFace
import com.tapvault.ui.components.PrimaryButton
import com.tapvault.ui.theme.Tv
import com.tapvault.ui.vm.ScanState
import com.tapvault.ui.vm.ScanViewModel

@Composable
fun ScanScreen(onClose: () -> Unit, onSaved: () -> Unit) {
    val vm: ScanViewModel = viewModel()
    val state by vm.state.collectAsState()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        ReaderModeController.setEnabled(true)
        TagEvents.tags.collect { vm.onTag(it) }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Read Card", color = Tv.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Hold the tag to the back", color = Tv.TextFaint, fontSize = 11.sp)
            }
            GlassIconButton(Icons.Filled.Close, "Close", onClose)
        }
        Spacer(Modifier.height(12.dp))

        when (val s = state) {
            is ScanState.Scanning -> ScanningView()
            is ScanState.Error -> ErrorView(s.message) { vm.reset() }
            is ScanState.Found -> FoundView(
                vm = vm, card = s.card, onSaved = onSaved
            )
        }
    }
}

@Composable
private fun ScanningView() {
    val t = rememberInfiniteTransition(label = "radar")
    val p by t.animateFloat(0.7f, 1.3f, infiniteRepeatable(tween(2000), RepeatMode.Restart), label = "p")
    val a by t.animateFloat(0.9f, 0f, infiniteRepeatable(tween(2000), RepeatMode.Restart), label = "a")

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(190.dp)) {
            Box(
                Modifier.size(180.dp).scale(p).clip(CircleShape)
                    .border(1.5.dp, Tv.Accent.copy(alpha = a), CircleShape)
            )
            Box(
                Modifier.size(92.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Tv.Accent, Tv.Accent2))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Contactless, null, tint = Tv.Bg, modifier = Modifier.size(42.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Scanning…", color = Tv.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Keep the card still against the upper back of your phone.",
            color = Tv.TextDim, fontSize = 13.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 40.dp)
        )
        Spacer(Modifier.height(24.dp))
        GlassCard(fill = Tv.Warn.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
            Text(
                "125 kHz fobs (HID / EM) won't read — phones are 13.56 MHz only.",
                color = Tv.TextDim, fontSize = 11.5.sp
            )
        }
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Couldn't read that card", color = Tv.Bad, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(message, color = Tv.TextDim, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Try again", onClick = onRetry, modifier = Modifier.padding(horizontal = 40.dp))
    }
}

@Composable
private fun FoundView(vm: ScanViewModel, card: com.tapvault.data.model.Card, onSaved: () -> Unit) {
    var name by remember { mutableStateOf(card.name) }
    var color by remember { mutableStateOf(card.color) }

    Column {
        NfcCardFace(card = card.copy(name = name.ifBlank { card.name }, color = color))
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Card name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Tv.Accent,
                unfocusedBorderColor = Tv.Stroke,
                focusedLabelColor = Tv.Accent,
                unfocusedLabelColor = Tv.TextFaint,
                focusedTextColor = Tv.Text,
                unfocusedTextColor = Tv.Text,
                cursorColor = Tv.Accent2
            )
        )
        Spacer(Modifier.height(14.dp))
        Text("Color", color = Tv.TextDim, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CardColor.entries.forEach { c ->
                Box(
                    Modifier.size(34.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(c.start, c.end)))
                        .border(
                            width = if (c == color) 2.5.dp else 0.dp,
                            color = Color.White, shape = CircleShape
                        )
                        .clickable { color = c }
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Save to vault", modifier = Modifier.fillMaxWidth()) {
            vm.save(card, name, color, onSaved)
        }
    }
}
