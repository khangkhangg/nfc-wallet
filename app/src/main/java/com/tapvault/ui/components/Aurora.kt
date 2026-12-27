package com.tapvault.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * The app backdrop. Deliberately still and monochrome: a near-black vertical
 * wash with a single faint highlight behind the top of the screen, so content
 * has depth without any colour or motion. No animated gradients — the quiet is
 * the point.
 */
@Composable
fun AppBackground(modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF0C0C0E),
                    1f to Color(0xFF070708)
                )
            )
    ) {
        // A whisper of light up top — ~4% white, no hue.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.045f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * -0.02f),
                radius = size.width * 0.95f
            ),
            radius = size.width * 0.95f,
            center = Offset(size.width * 0.5f, size.height * -0.02f)
        )
    }
}
