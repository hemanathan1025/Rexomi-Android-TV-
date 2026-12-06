package com.rexomi.tv.presentation.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors
import kotlinx.coroutines.delay

private const val SAMPLE_VIDEO_URL = "https://samplelib.com/mp4/sample-30s.mp4"

@Composable
fun PlayerScreen(onNavigate: (String) -> Unit = {}, onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var playing by remember { mutableStateOf(false) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var fullscreen by remember { mutableStateOf(false) }

    val playFocus = remember { FocusRequester() }

    val player = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(SAMPLE_VIDEO_URL)
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playing = isPlaying
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = (playbackState == Player.STATE_BUFFERING)
                if (playbackState == Player.STATE_READY) {
                    durationMs = player.duration.coerceAtLeast(0L)
                    errorMessage = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                errorMessage = error.localizedMessage ?: "Playback Error"
                playing = false
                isBuffering = false
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    DisposableEffect(lifecycleOwner, player) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> player.pause()
                Lifecycle.Event.ON_RESUME -> {
                    if (playing) player.play()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(player, playing) {
        while (true) {
            if (player.playbackState == Player.STATE_READY || playing) {
                currentPositionMs = player.currentPosition.coerceAtLeast(0L)
                if (player.duration > 0) {
                    durationMs = player.duration
                }
            }
            delay(200L)
        }
    }

    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { playFocus.requestFocus() }

    TvPage {
        Column(
            Modifier
                .fillMaxSize()
                .background(RexomiColors.Background),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (!fullscreen) {
                Column {
                    Text("Sample Video Playback", color = RexomiColors.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Sample 30s MP4  •  Media3 ExoPlayer", color = RexomiColors.Primary, fontSize = 15.sp)
                }
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
                    .background(RexomiColors.Surface1, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            this.player = player
                        }
                    },
                    update = { view ->
                        view.player = player
                    },
                    modifier = Modifier.fillMaxSize()
                )

                if (isBuffering && errorMessage == null) {
                    Box(
                        Modifier
                            .background(RexomiColors.Background.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text("Loading video...", color = RexomiColors.Text, fontSize = 16.sp)
                    }
                }

                if (errorMessage != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .background(RexomiColors.Background.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                            .padding(24.dp)
                    ) {
                        Text("Playback error", color = RexomiColors.Accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(errorMessage ?: "", color = RexomiColors.Text, fontSize = 14.sp)
                        Spacer(Modifier.height(16.dp))
                        TvActionButton("Retry", focusRequester = playFocus) {
                            errorMessage = null
                            player.prepare()
                            player.play()
                        }
                    }
                }
            }

            if (!fullscreen) {
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatTime(currentPositionMs), color = RexomiColors.Primary, fontSize = 13.sp)
                        Text(formatTime(durationMs), color = RexomiColors.Primary, fontSize = 13.sp)
                    }
                    val progressFraction = if (durationMs > 0) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                    Box(Modifier.fillMaxWidth().height(7.dp).background(RexomiColors.Surface2, RoundedCornerShape(8.dp))) {
                        Box(Modifier.fillMaxWidth(progressFraction).height(7.dp).background(RexomiColors.Accent, RoundedCornerShape(8.dp)))
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TvActionButton("« 10s") {
                                val target = (player.currentPosition - 10_000L).coerceAtLeast(0L)
                                player.seekTo(target)
                                currentPositionMs = target
                            }
                            TvActionButton(
                                if (playing) "Pause" else "Play",
                                selected = true,
                                focusRequester = playFocus
                            ) {
                                if (playing) {
                                    player.pause()
                                } else {
                                    if (errorMessage != null) {
                                        errorMessage = null
                                        player.prepare()
                                    }
                                    player.play()
                                }
                            }
                            TvActionButton("10s »") {
                                val max = if (durationMs > 0) durationMs else player.duration
                                val target = (player.currentPosition + 10_000L).coerceAtMost(if (max > 0) max else Long.MAX_VALUE)
                                player.seekTo(target)
                                currentPositionMs = target
                            }
                            TvActionButton("Audio") { onNavigate(ScreenRoutes.AudioSubtitles) }
                            TvActionButton("Subtitles") { onNavigate(ScreenRoutes.AudioSubtitles) }
                            TvActionButton(if (fullscreen) "Exit full" else "Fullscreen") { fullscreen = !fullscreen }
                        }
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    TvActionButton(if (playing) "Pause" else "Play", selected = true, focusRequester = playFocus) {
                        if (playing) player.pause() else player.play()
                    }
                    TvActionButton("Exit fullscreen") { fullscreen = false }
                }
            }
        }
    }
}

private fun formatTime(millis: Long): String {
    if (millis <= 0L) return "0:00"
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}

