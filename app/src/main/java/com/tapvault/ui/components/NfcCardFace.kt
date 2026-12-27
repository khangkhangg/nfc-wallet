package com.tapvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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

/** The credit-card style face used in the vault list and detail hero. */
@Composable
fun NfcCardFace(
    card: Card,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(18.dp)
    val base = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(Brush.linearGradient(listOf(card.color.start, card.color.end)))
    val clickable = if (onClick != null) base.clickable { onClick() } else base

    Box(clickable) {
        // diagonal sheen
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        0f to Color.White.copy(alpha = 0.28f),
                        0.42f to Color.Transparent
                    )
                )
        )
        Column(Modifier.padding(16.dp)) {
            Text(card.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(card.techType, color = Color.White.copy(alpha = 0.82f), fontSize = 11.sp)
            Spacer(Modifier.height(14.dp))
            Text(
                "UID · ${card.uid}",
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.6.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(width = 30.dp, height = 22.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFFFFE9A8), Color(0xFFC9A24A))))
                )
                Spacer(Modifier.weight(1f))
                CapabilityBadge(card.capability)
            }
        }
    }
}
