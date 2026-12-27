package com.tapvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Column
import com.tapvault.data.model.CardCapability
import com.tapvault.ui.theme.Tv

/**
 * A flat surface panel: solid dark fill, a single hairline stroke, tight
 * corners. No blur, no gloss — the restraint is what makes it read as
 * intentional rather than decorative.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    fill: Color = Tv.Surface,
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
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Tv.Surface)
            .border(BorderStroke(1.dp, Tv.StrokeSoft), RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription, tint = Tv.Text.copy(alpha = 0.9f), modifier = Modifier.size(18.dp))
    }
}

/** The signature control: solid white, black label. One per screen, at most. */
@Composable
fun PrimaryButton(text: String, icon: ImageVector? = null, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Tv.Accent)
            .clickable { onClick() }
            .padding(vertical = 15.dp, horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = Tv.Bg, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
        }
        Text(text, color = Tv.Bg, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 0.2.sp)
    }
}

/** The quiet sibling: transparent, hairline outline, white label. */
@Composable
fun GhostButton(text: String, icon: ImageVector? = null, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Tv.Surface)
            .border(BorderStroke(1.dp, Tv.Stroke), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 15.dp, horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = Tv.Text, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
        }
        Text(text, color = Tv.Text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, letterSpacing = 0.2.sp)
    }
}

/**
 * The capability chip — the one place colour is load-bearing. A filled dot in
 * the full semantic colour, then the label. Dot carries the signal; the text
 * stays near-neutral so a wall of cards doesn't turn into a wall of colour.
 */
@Composable
fun CapabilityBadge(capability: CardCapability, modifier: Modifier = Modifier) {
    val dot = when (capability) {
        CardCapability.PHONE_EMULATE -> Tv.Ok
        CardCapability.CLONE_TO_TAG -> Tv.Warn
        CardCapability.READ_ONLY -> Tv.Bad
    }
    Row(
        modifier
            .clip(RoundedCornerShape(100))
            .background(Color(0x14FFFFFF))
            .border(BorderStroke(1.dp, Tv.StrokeSoft), RoundedCornerShape(100))
            .padding(start = 8.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.size(6.dp))
        Text(
            text = capability.label.uppercase(),
            color = Tv.Text.copy(alpha = 0.92f),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}
