package com.rexomi.tv.components.profile

import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.rexomi.tv.core.profile.RexomiProfiles

@Composable
fun ProfileAvatar(
    avatarIndex: Int,
    profileName: String,
    modifier: Modifier = Modifier,
) {
    val style = RexomiProfiles.avatarStyle(avatarIndex)
    val seed = profileName.ifBlank { "Rexomi" }
    val imageUrl = remember(style, seed) {
        "https://api.dicebear.com/11.x/$style/png?seed=${Uri.encode(seed)}&size=256"
    }
    key(imageUrl) {
        var imageLoaded by remember { mutableStateOf(false) }
        val transition = rememberInfiniteTransition(label = "avatarGloss")
        val glossAlpha by transition.animateFloat(
            initialValue = 0.08f,
            targetValue = 0.2f,
            animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
            label = "glossAlpha",
        )
        Box(
            modifier.clip(CircleShape).background(RexomiProfiles.avatarColor(avatarIndex)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                profileName.firstOrNull()?.uppercase() ?: "R",
                Modifier.alpha(if (imageLoaded) 0f else 0.82f),
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
            )
            AsyncImage(
                model = imageUrl,
                contentDescription = "${RexomiProfiles.avatarName(avatarIndex)} profile avatar for $profileName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(if (imageLoaded) 1f else 0f),
                onSuccess = { imageLoaded = true },
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.linearGradient(
                        0f to Color.White.copy(alpha = glossAlpha),
                        0.38f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.28f),
                    ),
                ),
            )
        }
    }
}
