package com.tapvault.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.tapvault.ui.theme.Tv

/**
 * Soft animated aurora. Uses radial gradients that fade to transparent rather than a
 * platform blur, so the glow renders identically on every supported API level.
 */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(18000), RepeatMode.Reverse),
        label = "drift"
    )

    Canvas(modifier.fillMaxSize().background(Tv.Bg)) {
        val w = size.width
        val h = size.height

        fun blob(color: Color, cx: Float, cy: Float, radius: Float, alpha: Float = 0.75f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = radius
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
        }

        blob(Tv.Blob1, w * (-0.05f + 0.10f * drift), h * (-0.02f + 0.08f * drift), w * 0.85f)
        blob(Tv.Blob2, w * (1.00f - 0.12f * drift), h * (1.05f - 0.10f * drift), w * 0.95f)
        blob(Tv.Blob3, w * (0.55f + 0.08f * drift), h * (0.40f - 0.06f * drift), w * 0.70f, 0.50f)
        blob(Tv.Blob4, w * (0.05f + 0.06f * drift), h * (0.85f - 0.05f * drift), w * 0.65f, 0.45f)
    }
}
