package com.tapvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapvault.data.model.CardCapability
import com.tapvault.ui.theme.Tv

/** Frosted-glass surface: translucent fill + hairline stroke + rounded corners. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    fill: Color = Tv.Glass,
    padding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val base = modifier
        .clip(shape)
        .background(fill)
        .border(BorderStroke(1.dp, Tv.Stroke), shape)
    val clickable = if (onClick != null) base.clickable { onClick() } else base
    Column(clickable.padding(padding), content = content)
}

@Composable
fun GlassIconButton(icon: ImageVector, contentDescription: String?, onClick: () -> Unit) {
    Box(
        Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Tv.Glass)
            .border(BorderStroke(1.dp, Tv.StrokeSoft), RoundedCornerShape(13.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription, tint = Tv.Text.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
    }
}

@Composable
fun PrimaryButton(text: String, icon: ImageVector? = null, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(Tv.Accent, Tv.Accent2)))
            .clickable { onClick() }
            .padding(vertical = 14.dp, horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = Tv.Bg, modifier = Modifier.size(18.dp).padding(end = 0.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
        }
        Text(text, color = Tv.Bg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun GhostButton(text: String, icon: ImageVector? = null, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Tv.Glass)
            .border(BorderStroke(1.dp, Tv.Stroke), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 14.dp, horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = Tv.Text, modifier = Modifier.size(18.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
        }
        Text(text, color = Tv.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun CapabilityBadge(capability: CardCapability, modifier: Modifier = Modifier) {
    val (bg, fg) = when (capability) {
        CardCapability.PHONE_EMULATE -> Tv.Ok.copy(alpha = 0.26f) to Color(0xFFC7FFE6)
        CardCapability.CLONE_TO_TAG -> Tv.Warn.copy(alpha = 0.26f) to Color(0xFFFFE4C2)
        CardCapability.READ_ONLY -> Tv.Bad.copy(alpha = 0.26f) to Color(0xFFFFD2DC)
    }
    Text(
        text = capability.label.uppercase(),
        color = fg,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.4.sp,
        modifier = modifier
            .clip(RoundedCornerShape(100))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    )
}
