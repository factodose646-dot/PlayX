package com.zaidiinteractive.playx.video

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.zaidiinteractive.playx.app.theme.PlayXColors
import com.zaidiinteractive.playx.app.ui.formatDurationMs
import kotlinx.coroutines.delay

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    onBack: () -> Unit,
    viewModel: VideoPlayerViewModel = hiltViewModel()
) {
    val snapshot by viewModel.playbackSnapshot.collectAsStateWithLifecycle()
    val player by viewModel.player.collectAsStateWithLifecycle()
    val videoConfig by viewModel.videoConfig.collectAsStateWithLifecycle()
    val controlsLocked by viewModel.controlsLocked.collectAsStateWithLifecycle()

    var controlsVisible by remember { mutableStateOf(true) }
    var showTracksSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }

    val context = LocalContext.current
    DisposableEffect(context) {
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    LaunchedEffect(controlsVisible, snapshot.isPlaying, controlsLocked) {
        if (controlsVisible && snapshot.isPlaying && !controlsLocked) {
            delay(4_000L)
            controlsVisible = false
        }
    }

    val resizeMode = when (videoConfig.aspectMode) {
        VideoAspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        VideoAspectMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        VideoAspectMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        VideoAspectMode.FIXED_WIDTH -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
        VideoAspectMode.FIXED_HEIGHT -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_HEIGHT
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                controlsVisible = !controlsVisible
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    keepScreenOn = true
                }
            },
            update = { view ->
                if (view.player !== player) {
                    view.player = player
                }
                view.resizeMode = resizeMode
            },
            onRelease = { view ->
                view.player = null
            },
            modifier = Modifier.fillMaxSize()
        )

        if (snapshot.isBuffering) {
            CircularProgressIndicator(
                color = PlayXColors.CyanBright,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            if (controlsLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(16.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.toggleLockControls() },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .clip(CircleShape)
                            .background(PlayXColors.Charcoal.copy(alpha = 0.85f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Unlock controls",
                            tint = PlayXColors.CyanBright
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.72f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.80f)
                                )
                            )
                        )
                        .safeDrawingPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    // Top Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = PlayXColors.TextPrimary
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = snapshot.currentTitle.ifBlank { "PlayX Video" },
                                style = MaterialTheme.typography.titleMedium,
                                color = PlayXColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = videoConfig.aspectMode.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = PlayXColors.CyanBright
                            )
                        }

                        IconButton(onClick = { showTracksSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Subtitles,
                                contentDescription = "Audio and Subtitle tracks",
                                tint = PlayXColors.TextPrimary
                            )
                        }
                        IconButton(onClick = { showSpeedSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = "Playback speed",
                                tint = PlayXColors.TextPrimary
                            )
                        }
                    }

                    // Center Transport Controls
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = viewModel::skipPrevious,
                            enabled = snapshot.hasPrevious
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous",
                                tint = if (snapshot.hasPrevious) PlayXColors.TextPrimary else PlayXColors.TextMuted,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        IconButton(onClick = viewModel::seekBackward) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "Rewind 10 seconds",
                                tint = PlayXColors.TextPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Surface(
                            color = PlayXColors.PurplePrimary,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(64.dp)
                                .clickable(onClick = viewModel::togglePlayPause)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (snapshot.isPlaying) {
                                        Icons.Rounded.Pause
                                    } else {
                                        Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = if (snapshot.isPlaying) "Pause" else "Play",
                                    tint = PlayXColors.TextPrimary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        IconButton(onClick = viewModel::seekForward) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "Forward 10 seconds",
                                tint = PlayXColors.TextPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        IconButton(
                            onClick = viewModel::skipNext,
                            enabled = snapshot.hasNext
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                tint = if (snapshot.hasNext) PlayXColors.TextPrimary else PlayXColors.TextMuted,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    // Bottom Scrubber & Quick Actions
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                    ) {
                        val duration = snapshot.durationMs.coerceAtLeast(1L)
                        Slider(
                            value = snapshot.positionMs.coerceIn(0L, duration).toFloat(),
                            onValueChange = { viewModel.seekTo(it.toLong()) },
                            valueRange = 0f..duration.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = PlayXColors.CyanBright,
                                activeTrackColor = PlayXColors.PurpleBright,
                                inactiveTrackColor = PlayXColors.SurfaceBorder
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${formatDurationMs(snapshot.positionMs)} / ${formatDurationMs(snapshot.durationMs)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PlayXColors.TextPrimary
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = viewModel::toggleLockControls) {
                                    Icon(
                                        imageVector = Icons.Rounded.LockOpen,
                                        contentDescription = "Lock controls",
                                        tint = PlayXColors.TextPrimary
                                    )
                                }
                                IconButton(onClick = viewModel::cycleAspectMode) {
                                    Icon(
                                        imageVector = Icons.Rounded.AspectRatio,
                                        contentDescription = "Cycle aspect ratio",
                                        tint = PlayXColors.CyanBright
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (snapshot.errorMessage != null) {
            Surface(
                color = PlayXColors.Charcoal,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Playback Error",
                        style = MaterialTheme.typography.titleMedium,
                        color = PlayXColors.ErrorRed
                    )
                    Text(
                        text = snapshot.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlayXColors.TextSecondary
                    )
                    TextButton(onClick = viewModel::clearError) {
                        Text("Dismiss", color = PlayXColors.CyanBright)
                    }
                }
            }
        }
    }

    if (showTracksSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTracksSheet = false },
            containerColor = PlayXColors.Charcoal,
            contentColor = PlayXColors.TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Audio Tracks", style = MaterialTheme.typography.titleMedium)
                if (snapshot.audioTracks.isEmpty()) {
                    Text(
                        text = "No alternate audio tracks detected",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlayXColors.TextSecondary
                    )
                } else {
                    snapshot.audioTracks.forEach { track ->
                        TextButton(
                            onClick = {
                                viewModel.selectTrack(track)
                                showTracksSheet = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (track.isSelected) "• ${track.label}" else track.label,
                                color = if (track.isSelected) PlayXColors.CyanBright else PlayXColors.TextPrimary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text("Subtitles", style = MaterialTheme.typography.titleMedium)
                TextButton(
                    onClick = {
                        viewModel.disableSubtitles()
                        showTracksSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (snapshot.subtitlesDisabled) "• Off" else "Off",
                        color = if (snapshot.subtitlesDisabled) PlayXColors.CyanBright else PlayXColors.TextPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                snapshot.subtitleTracks.forEach { sub ->
                    TextButton(
                        onClick = {
                            viewModel.selectTrack(sub)
                            showTracksSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (sub.isSelected) "• ${sub.label}" else sub.label,
                            color = if (sub.isSelected) PlayXColors.CyanBright else PlayXColors.TextPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showSpeedSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSpeedSheet = false },
            containerColor = PlayXColors.Charcoal,
            contentColor = PlayXColors.TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Playback Speed", style = MaterialTheme.typography.titleMedium)
                listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                    val selected = kotlin.math.abs(snapshot.playbackSpeed - speed) < 0.05f
                    TextButton(
                        onClick = {
                            viewModel.setPlaybackSpeed(speed)
                            showSpeedSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (selected) "• ${speed}x" else "${speed}x",
                            color = if (selected) PlayXColors.PurpleBright else PlayXColors.TextPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
