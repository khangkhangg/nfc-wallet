package com.tapvault.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tapvault.nfc.ReaderModeController
import com.tapvault.nfc.TagEvents
import com.tapvault.ui.components.GlassCard
import com.tapvault.ui.components.GlassIconButton
import com.tapvault.ui.components.PrimaryButton
import com.tapvault.ui.theme.Tv
import com.tapvault.ui.vm.CloneState
import com.tapvault.ui.vm.CloneViewModel

@Composable
fun CloneScreen(id: Long, vaultVm: com.tapvault.ui.vm.VaultViewModel, onClose: () -> Unit) {
    val vm: CloneViewModel = viewModel()
    val cards by vaultVm.cards.collectAsState()
    val card = cards.firstOrNull { it.id == id }
    val state by vm.state.collectAsState()

    LaunchedEffect(id) {
        card?.let { vm.arm(it.dump) }
        ReaderModeController.setEnabled(true)
        TagEvents.tags.collect { vm.onTag(it) }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Cloning", color = Tv.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("→ blank 13.56 MHz tag", color = Tv.TextFaint, fontSize = 11.sp)
            }
            GlassIconButton(Icons.Filled.Close, "Close", onClose)
        }
        Spacer(Modifier.height(16.dp))

        when (val s = state) {
            is CloneState.WaitingForTag -> Waiting()
            is CloneState.Writing -> Progress(s.done, s.total)
            is CloneState.Success -> Finished(true, "Clone complete", "Written and verified. Test the tag on your device.", onClose)
            is CloneState.Error -> Finished(false, "Write failed", s.message) { vm.reset() }
        }
    }
}

@Composable
private fun Waiting() {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Filled.Contactless, null, tint = Tv.Accent, modifier = Modifier.size(80.dp))
        Spacer(Modifier.height(16.dp))
        Text("Hold a blank tag to the phone", color = Tv.Text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Use a writable tag of the same family (e.g. a magic MIFARE or NTAG). Keep it still while writing.",
            color = Tv.TextDim, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

@Composable
private fun Progress(done: Int, total: Int) {
    val fraction = if (total == 0) 0f else done.toFloat() / total
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
            Canvas(Modifier.size(160.dp)) {
                val stroke = 9.dp.toPx()
                drawArc(
                    color = Tv.StrokeSoft, startAngle = -90f, sweepAngle = 360f, useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                    size = Size(size.width - stroke, size.height - stroke),
                    topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2)
                )
                drawArc(
                    brush = Brush.linearGradient(listOf(Tv.Accent, Tv.Accent2)),
                    startAngle = -90f, sweepAngle = 360f * fraction, useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                    size = Size(size.width - stroke, size.height - stroke),
                    topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${(fraction * 100).toInt()}%", color = Tv.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("WRITING", color = Tv.TextFaint, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Writing block $done of $total — keep the tag still", color = Tv.TextDim, fontSize = 13.sp)
    }
}

@Composable
private fun Finished(ok: Boolean, title: String, message: String, onAction: () -> Unit) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(
            Modifier.size(96.dp).padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (ok) Icons.Filled.Check else Icons.Filled.Close,
                null, tint = if (ok) Tv.Ok else Tv.Bad, modifier = Modifier.size(72.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(title, color = if (ok) Tv.Ok else Tv.Bad, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(message, color = Tv.TextDim, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
        Spacer(Modifier.height(20.dp))
        if (ok) {
            PrimaryButton("Done", modifier = Modifier.padding(horizontal = 40.dp), onClick = onAction)
        } else {
            GlassCard(modifier = Modifier.fillMaxWidth(), onClick = onAction) {
                Text("Tap to try again", color = Tv.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
