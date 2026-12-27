package com.tapvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapvault.data.model.Card
import com.tapvault.ui.theme.Tv

/**
 * A card face in the wallet. Graphite, not gradient: a dark brushed panel with
 * a hairline border, a brushed-metal contact, and the card's accent shown only
 * as a short marker beside the name. The capability chip carries the colour.
 */
@Composable
fun NfcCardFace(
    card: Card,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(16.dp)
    val base = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(
            Brush.linearGradient(listOf(Color(0xFF1D1D20), Color(0xFF0E0E10)))
        )
        .border(BorderStroke(1.dp, Tv.Stroke), shape)
    val clickable = if (onClick != null) base.clickable { onClick() } else base

    Box(clickable) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // accent marker — the only tint on the card itself
                Box(
                    Modifier
                        .size(width = 3.dp, height = 18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(card.color.accent)
                )
                Spacer(Modifier.size(10.dp))
                Column {
                    Text(card.name, color = Tv.Text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(card.techType, color = Tv.TextDim, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "UID · ${card.uid}",
                color = Tv.Text.copy(alpha = 0.78f),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.6.sp
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                // brushed-metal contact — monochrome
                Box(
                    Modifier
                        .size(width = 30.dp, height = 22.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFFD4D4D8), Color(0xFF8A8A90))))
                        .border(BorderStroke(0.5.dp, Color(0x33000000)), RoundedCornerShape(5.dp))
                )
                Spacer(Modifier.weight(1f))
                CapabilityBadge(card.capability)
            }
        }
    }
}
