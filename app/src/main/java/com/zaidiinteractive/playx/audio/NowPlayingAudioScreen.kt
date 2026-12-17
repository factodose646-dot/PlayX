package com.zaidiinteractive.playx.audio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.zaidiinteractive.playx.app.theme.PlayXColors
import com.zaidiinteractive.playx.app.ui.formatDurationMs

@Composable
fun NowPlayingAudioScreen(
    onBack: () -> Unit,
    viewModel: AudioViewModel = hiltViewModel()
) {
    val snapshot by viewModel.playbackSnapshot.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PlayXColors.Charcoal, PlayXColors.Obsidian)
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = PlayXColors.TextPrimary
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "NOW PLAYING",
                    style = MaterialTheme.typography.labelMedium,
                    color = PlayXColors.CyanBright
                )
                if (snapshot.queueSize > 0) {
                    Text(
                        text = "Track ${snapshot.currentIndex + 1} of ${snapshot.queueSize}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlayXColors.TextSecondary
                    )
                }
            }

            TextButton(onClick = viewModel::cyclePlaybackSpeed) {
                Text(
                    text = "${snapshot.playbackSpeed}x",
                    color = PlayXColors.PurpleBright
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Artwork Prism Emblem
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            PlayXColors.PurpleContainer,
                            PlayXColors.Charcoal,
                            PlayXColors.CyanContainer
                        )
                    )
                )
                .border(1.dp, PlayXColors.SurfaceBorder, RoundedCornerShape(32.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = PlayXColors.CyanBright,
                modifier = Modifier.size(92.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = snapshot.currentTitle.ifBlank { "No Track Active" },
            style = MaterialTheme.typography.headlineMedium,
            color = PlayXColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = snapshot.currentSubtitle.ifBlank { "ZAIDI INTERACTIVE · PlayX Audio" },
            style = MaterialTheme.typography.bodyMedium,
            color = PlayXColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Seekbar
        val duration = snapshot.durationMs.coerceAtLeast(1L)
        Slider(
            value = snapshot.positionMs.coerceIn(0L, duration).toFloat(),
            onValueChange = { viewModel.seekTo(it.toLong()) },
            valueRange = 0f..duration.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = PlayXColors.CyanBright,
                activeTrackColor = PlayXColors.PurplePrimary,
                inactiveTrackColor = PlayXColors.SurfaceBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDurationMs(snapshot.positionMs),
                style = MaterialTheme.typography.labelMedium,
                color = PlayXColors.TextSecondary
            )
            Text(
                text = formatDurationMs(snapshot.durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = PlayXColors.TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Transport Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = viewModel::toggleShuffle) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (snapshot.shuffleEnabled) PlayXColors.CyanBright else PlayXColors.TextSecondary
                )
            }

            IconButton(onClick = viewModel::skipPrevious) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous",
                    tint = PlayXColors.TextPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }

            Surface(
                color = PlayXColors.PurplePrimary,
                shape = CircleShape,
                modifier = Modifier
                    .size(72.dp)
                    .clickable(onClick = viewModel::togglePlayPause)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (snapshot.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (snapshot.isPlaying) "Pause" else "Play",
                        tint = PlayXColors.TextPrimary,
                        modifier = Modifier.size(38.dp)
                    )
                }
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

            IconButton(onClick = viewModel::cycleRepeatMode) {
                val repeatIcon = if (snapshot.repeatMode == Player.REPEAT_MODE_ONE) {
                    Icons.Rounded.RepeatOne
                } else {
                    Icons.Rounded.Repeat
                }
                val repeatActive = snapshot.repeatMode != Player.REPEAT_MODE_OFF
                Icon(
                    imageVector = repeatIcon,
                    contentDescription = "Repeat mode",
                    tint = if (repeatActive) PlayXColors.CyanBright else PlayXColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}
