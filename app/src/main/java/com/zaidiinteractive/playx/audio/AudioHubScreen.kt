package com.zaidiinteractive.playx.audio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaidiinteractive.playx.app.theme.PlayXColors
import com.zaidiinteractive.playx.app.ui.formatDurationMs

@Composable
fun AudioHubScreen(
    onOpenNowPlaying: () -> Unit,
    viewModel: AudioViewModel = hiltViewModel()
) {
    val tracks by viewModel.audioTracks.collectAsStateWithLifecycle(initialValue = emptyList())
    val snapshot by viewModel.playbackSnapshot.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PlayXColors.Obsidian)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Audio Hub",
                style = MaterialTheme.typography.headlineMedium,
                color = PlayXColors.TextPrimary
            )
            Text(
                text = "${tracks.size} local tracks · Background MediaSessionService",
                style = MaterialTheme.typography.bodyMedium,
                color = PlayXColors.TextSecondary
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        tracks.firstOrNull()?.let { first ->
                            viewModel.playTrack(first, tracks)
                            onOpenNowPlaying()
                        }
                    },
                    enabled = tracks.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlayXColors.PurplePrimary,
                        contentColor = PlayXColors.TextPrimary
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Play All")
                }

                OutlinedButton(
                    onClick = {
                        if (tracks.isNotEmpty()) {
                            val randomTrack = tracks.random()
                            viewModel.playTrack(randomTrack, tracks.shuffled())
                            onOpenNowPlaying()
                        }
                    },
                    enabled = tracks.isNotEmpty(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = PlayXColors.CyanBright
                    )
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Shuffle")
                }
            }
        }

        if (tracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No audio tracks loaded yet. Grant audio permission or mount a folder in Library.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlayXColors.TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tracks, key = { it.id }) { track ->
                    val isActive = snapshot.currentMediaId == track.id
                    Surface(
                        color = if (isActive) PlayXColors.PurpleContainer else PlayXColors.SurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (isActive) PlayXColors.PurplePrimary else PlayXColors.SurfaceBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                viewModel.playTrack(track, tracks)
                                onOpenNowPlaying()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PlayXColors.Charcoal),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isActive) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = if (isActive) PlayXColors.CyanBright else PlayXColors.PurpleBright
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title.ifBlank { track.displayName },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PlayXColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subtitle = listOfNotNull(
                                    track.artist?.takeIf { it.isNotBlank() },
                                    track.album?.takeIf { it.isNotBlank() },
                                    formatDurationMs(track.durationMs).takeIf { track.durationMs > 0L }
                                ).joinToString(" · ")
                                if (subtitle.isNotEmpty()) {
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PlayXColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
