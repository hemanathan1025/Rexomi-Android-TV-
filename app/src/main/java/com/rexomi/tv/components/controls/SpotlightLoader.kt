package com.rexomi.tv.components.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.core.theme.RexomiColors

@Composable
fun SpotlightLoader(
    modifier: Modifier = Modifier,
    phase: Float,
    message: String? = null,
) {
    val transition = rememberInfiniteTransition(label = "spotlightMotion")
    val motion by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Restart),
        label = "beamMotion",
    )
    val animatedPhase = (phase + motion).rem(1f)
    Box(
        modifier = modifier.background(Color(0xFF101210)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val sweep = animatedPhase.coerceIn(0f, 1f)
            val cone = Path().apply {
                moveTo(0f, size.height * 0.32f)
                lineTo(size.width * (0.48f + sweep * 0.28f), 0f)
                lineTo(size.width, size.height * 0.12f)
                lineTo(size.width, size.height * 0.88f)
                lineTo(size.width * (0.48f + sweep * 0.28f), size.height)
                lineTo(0f, size.height * 0.68f)
                close()
            }
            drawPath(
                cone,
                Brush.horizontalGradient(
                    0f to Color(0x00D5F5D7),
                    (0.18f + sweep * 0.5f).coerceIn(0.2f, 0.86f) to Color(0x333CCB68),
                    1f to Color(0x003CCB68),
                ),
            )
            repeat(18) { index ->
                val travel = (sweep + index * 0.137f) % 1f
                val x = size.width * travel
                val centerY = size.height * (0.5f + ((index % 5) - 2) * 0.11f)
                val spread = (0.08f + travel * 0.25f) * size.height
                val y = (centerY + spread * kotlin.math.sin((index * 1.7f + sweep * 6.28f).toDouble()).toFloat())
                    .coerceIn(size.height * 0.04f, size.height * 0.96f)
                val radius = (1.1f + (index % 3) * 0.65f).dp.toPx()
                drawCircle(
                    color = Color(0xFFE7FFE8).copy(alpha = 0.28f + 0.55f * (1f - travel)),
                    radius = radius,
                    center = Offset(x, y),
                )
            }
        }
        if (message != null) {
            Text(message, color = RexomiColors.Text, fontSize = 17.sp)
        }
    }
}
