package com.rexomi.tv.presentation.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SAMPLE_VIDEO_URL = "https://samplelib.com/mp4/sample-30s.mp4"
private const val SAMPLE_CONTENT_ID = "sample_30s"
private const val SAMPLE_TITLE = "Sample 30s MP4"

private data class TrackOption(
    val group: Tracks.Group,
    val index: Int,
    val label: String,
    val selected: Boolean,
)

@Composable
fun PlayerScreen(
    contentId: String = SAMPLE_CONTENT_ID,
    title: String = SAMPLE_TITLE,
    onBack: () -> Unit = {},
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val trackSelector = remember(context, contentId) { DefaultTrackSelector(context) }

    var playing by remember { mutableStateOf(false) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var fullscreen by remember { mutableStateOf(false) }
    var trackMenu by remember { mutableStateOf<Int?>(null) }
    var tracksVersion by remember { mutableIntStateOf(0) }

    val playFocus = remember { FocusRequester() }
    val seekFocus = remember { FocusRequester() }
    val player = remember(context, contentId) {
        ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .build()
            .apply {
                setMediaItem(MediaItem.Builder().setUri(SAMPLE_VIDEO_URL).setMediaId(contentId).build())
                RexomiProfiles.getPlaybackProgress(contentId)
                    ?.takeIf { !it.isCompleted && it.positionMs > 0L }
                    ?.let { seekTo(it.positionMs) }
                playWhenReady = true
                prepare()
            }
    }

    suspend fun persistProgress() {
        val position = player.currentPosition
        val duration = player.duration
        if (position > 0L && duration > 0L) {
            RexomiProfiles.savePlaybackProgress(
                context = appContext,
                contentId = contentId,
                title = title,
                positionMs = position,
                durationMs = duration,
            )
        }
    }

    fun saveProgressNow() = scope.launch { persistProgress() }

    fun exitPlayer() {
        scope.launch {
            persistProgress()
            onBack()
        }
    }

    val audioOptions = remember(tracksVersion) { player.currentTracks.toOptions(C.TRACK_TYPE_AUDIO) }
    val textOptions = remember(tracksVersion) { player.currentTracks.toOptions(C.TRACK_TYPE_TEXT) }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playing = isPlaying
                if (!isPlaying) saveProgressNow()
            }

            override fun onTracksChanged(tracks: Tracks) {
                tracksVersion++
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = player.duration.coerceAtLeast(0L)
                    errorMessage = null
                }
                if (playbackState == Player.STATE_ENDED) saveProgressNow()
            }

            override fun onPlayerError(error: PlaybackException) {
                errorMessage = error.localizedMessage ?: "Playback error. Check the network and retry."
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
                Lifecycle.Event.ON_PAUSE -> {
                    saveProgressNow()
                    player.pause()
                }
                Lifecycle.Event.ON_RESUME -> if (playing) player.play()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(player, playing) {
        while (true) {
            currentPositionMs = player.currentPosition.coerceAtLeast(0L)
            if (player.duration > 0L) durationMs = player.duration
            delay(200L)
        }
    }

    BackHandler {
        exitPlayer()
    }
    LaunchedEffect(Unit) { playFocus.requestFocus() }

    fun seekBy(deltaMs: Long) {
        val duration = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
        val target = (player.currentPosition + deltaMs).coerceIn(0L, duration)
        player.seekTo(target)
        currentPositionMs = target
        saveProgressNow()
    }

    fun selectTrack(option: TrackOption, type: Int) {
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(type, false)
            .setOverrideForType(TrackSelectionOverride(option.group.mediaTrackGroup, option.index))
            .build()
        trackMenu = null
    }

    Box(Modifier.fillMaxSize().background(RexomiColors.Background)) {
        Column(
            Modifier.fillMaxSize()
                .then(if (fullscreen) Modifier else Modifier.padding(horizontal = 52.dp, vertical = 30.dp))
                .background(RexomiColors.Background),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            if (!fullscreen) {
                Column {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TvActionButton("‹  Back", compact = true, onClick = {
                            exitPlayer()
                        })
                        Spacer(Modifier.weight(1f))
                        Text("Native playback", color = RexomiColors.Accent, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("$title  •  SampleLib MP4 test stream", color = RexomiColors.Primary, fontSize = 14.sp)
                }
            }

            Box(
                Modifier.fillMaxWidth().weight(1f)
                    .then(if (fullscreen) Modifier else Modifier.padding(vertical = 12.dp))
                    .background(if (fullscreen) Color.Black else RexomiColors.Surface1, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AndroidView(
                    factory = { ctx -> PlayerView(ctx).apply { useController = false; this.player = player } },
                    update = { it.player = player },
                    modifier = Modifier.fillMaxSize(),
                )

                if (isBuffering && errorMessage == null) {
                    Text(
                        "Loading video…", color = RexomiColors.Text, fontSize = 16.sp,
                        modifier = Modifier.background(RexomiColors.Background.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                    )
                }

                if (errorMessage != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.background(RexomiColors.Background.copy(alpha = 0.9f), RoundedCornerShape(12.dp))
                            .padding(24.dp),
                    ) {
                        Text("Playback error", color = RexomiColors.Accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(errorMessage.orEmpty(), color = RexomiColors.Text, fontSize = 14.sp)
                        Spacer(Modifier.height(16.dp))
                        TvActionButton("Retry", selected = true, focusRequester = playFocus) {
                            errorMessage = null
                            player.prepare()
                            player.play()
                        }
                    }
                }

                trackMenu?.let { type ->
                    val options = if (type == C.TRACK_TYPE_AUDIO) audioOptions else textOptions
                    Column(
                        Modifier.align(Alignment.TopEnd).padding(18.dp)
                            .background(RexomiColors.Background.copy(alpha = 0.94f), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(if (type == C.TRACK_TYPE_AUDIO) "Audio tracks" else "Subtitle tracks", color = RexomiColors.Text, fontWeight = FontWeight.Bold)
                        if (type == C.TRACK_TYPE_TEXT) {
                            TvActionButton("Off", compact = true) {
                                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
                                trackMenu = null
                            }
                        }
                        if (options.isEmpty()) {
                            Text(
                                if (type == C.TRACK_TYPE_AUDIO) "No audio track was provided by this MP4." else "No subtitle track was provided by this MP4.",
                                color = RexomiColors.Primary,
                                fontSize = 12.sp,
                            )
                        } else {
                            options.forEach { option ->
                                TvActionButton(option.label, selected = option.selected, compact = true) {
                                    selectTrack(option, type)
                                }
                            }
                        }
                    }
                }

                if (fullscreen) {
                    Column(
                        Modifier.align(Alignment.BottomCenter).padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("${formatTime(currentPositionMs)} / ${formatTime(durationMs)}", color = RexomiColors.Text, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TvActionButton("‹ Back", compact = true, onClick = { exitPlayer() })
                            TvActionButton("« 10s", compact = true, onClick = { seekBy(-10_000L) })
                            TvActionButton(if (playing) "Pause" else "Play", selected = true, focusRequester = playFocus) {
                                if (playing) player.pause() else player.play()
                            }
                            TvActionButton("10s »", compact = true, onClick = { seekBy(10_000L) })
                            TvActionButton("Audio", compact = true, onClick = { trackMenu = C.TRACK_TYPE_AUDIO })
                            TvActionButton("Subtitles", compact = true, onClick = { trackMenu = C.TRACK_TYPE_TEXT })
                            TvActionButton("Exit full", compact = true, onClick = { fullscreen = false })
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
                    val progress = if (durationMs > 0L) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                    Box(
                        Modifier.fillMaxWidth().height(14.dp)
                            .focusRequester(seekFocus)
                            .onKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                                when (event.key) {
                                    Key.DirectionLeft -> seekBy(-5_000L)
                                    Key.DirectionRight -> seekBy(5_000L)
                                    else -> return@onKeyEvent false
                                }
                                true
                            }
                            .focusable()
                            .background(RexomiColors.Surface2, RoundedCornerShape(8.dp)),
                    ) {
                        Box(Modifier.fillMaxWidth(progress).height(14.dp).background(RexomiColors.Accent, RoundedCornerShape(8.dp)))
                    }
                    Text("Select the progress bar and press Left or Right to seek 5 seconds", color = RexomiColors.Primary, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TvActionButton("« 10s", onClick = { seekBy(-10_000L) })
                            TvActionButton(if (playing) "Pause" else "Play", selected = true, focusRequester = playFocus) {
                                if (playing) {
                                    player.pause()
                                    saveProgressNow()
                                } else {
                                    if (errorMessage != null) {
                                        errorMessage = null
                                        player.prepare()
                                    }
                                    player.play()
                                }
                            }
                            TvActionButton("10s »", onClick = { seekBy(10_000L) })
                            TvActionButton("Audio", onClick = { trackMenu = if (trackMenu == C.TRACK_TYPE_AUDIO) null else C.TRACK_TYPE_AUDIO })
                            TvActionButton("Subtitles", onClick = { trackMenu = if (trackMenu == C.TRACK_TYPE_TEXT) null else C.TRACK_TYPE_TEXT })
                            TvActionButton("Fullscreen", onClick = { fullscreen = true })
                        }
                    }
                }
            }
        }
    }
}

private fun Tracks.toOptions(type: Int): List<TrackOption> = groups
    .filter { it.type == type }
    .flatMap { group ->
        (0 until group.length).filter { group.isTrackSupported(it) }.map { index ->
            val format = group.getTrackFormat(index)
            TrackOption(
                group = group,
                index = index,
                label = format.label?.takeIf { it.isNotBlank() }
                    ?: format.language?.takeIf { it.isNotBlank() }
                    ?: "${if (type == C.TRACK_TYPE_AUDIO) "Audio" else "Subtitle"} ${index + 1}",
                selected = group.isTrackSelected(index),
            )
        }
    }

private fun formatTime(millis: Long): String {
    if (millis <= 0L) return "0:00"
    val totalSeconds = millis / 1000
    return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60)
}
