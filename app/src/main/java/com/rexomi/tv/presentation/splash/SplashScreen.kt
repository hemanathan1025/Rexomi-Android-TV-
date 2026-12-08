package com.rexomi.tv.presentation.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.core.theme.RexomiColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit = {}) {
    val transition = rememberInfiniteTransition(label = "splashMotion")
    val glow by transition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "logoGlow",
    )
    val fade by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "brandFade",
    )
    LaunchedEffect(Unit) {
        delay(1_400)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0x33384832), RexomiColors.Background),
                    radius = 760f,
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            RexomiPlayMark(Modifier.size(width = 112.dp, height = 148.dp).scale(glow))
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Rexomi",
                color = RexomiColors.Text,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.5).sp,
                modifier = Modifier.alpha(fade),
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "STREAM IN A NEW LIGHT",
                color = RexomiColors.Primary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 5.sp,
                modifier = Modifier.alpha(fade),
            )
        }
    }
}

@Composable
private fun RexomiPlayMark(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val line = 3.dp.toPx()
        val left = size.width * 0.1f
        val right = size.width * 0.9f
        val top = size.height * 0.04f
        val bottom = size.height * 0.94f
        val radius = (right - left) / 2f

        val arch = Path().apply {
            moveTo(left, bottom)
            lineTo(left, top + radius)
            quadraticTo(left, top, left + radius, top)
            quadraticTo(right, top, right, top + radius)
            lineTo(right, bottom)
        }
        drawPath(
            path = arch,
            color = RexomiColors.Primary,
            style = Stroke(width = line),
        )

        val buttonSize = size.width * 0.5f
        val buttonTop = size.height * 0.26f
        drawRoundRect(
            color = RexomiColors.Accent,
            topLeft = Offset((size.width - buttonSize) / 2f, buttonTop),
            size = Size(buttonSize, buttonSize),
            cornerRadius = CornerRadius(buttonSize / 2f, buttonSize / 2f),
        )
        val play = Path().apply {
            moveTo(size.width * 0.46f, buttonTop + buttonSize * 0.29f)
            lineTo(size.width * 0.46f, buttonTop + buttonSize * 0.71f)
            lineTo(size.width * 0.73f, buttonTop + buttonSize * 0.5f)
            close()
        }
        drawPath(play, color = RexomiColors.Background)
    }
}
