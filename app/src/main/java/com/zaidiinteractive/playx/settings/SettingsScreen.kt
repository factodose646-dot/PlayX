package com.zaidiinteractive.playx.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaidiinteractive.playx.BuildConfig
import com.zaidiinteractive.playx.app.theme.PlayXColors

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PlayXColors.Obsidian),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PlayXColors.TextPrimary
                )
                Text(
                    text = "PlayX ${BuildConfig.VERSION_NAME} · ${BuildConfig.DEVELOPER_NAME}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlayXColors.CyanBright
                )
            }
        }

        // Decoder Selection & FFmpeg Status
        item {
            Surface(
                color = PlayXColors.SurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PlayXColors.SurfaceBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Media3 Decoder Engine",
                        style = MaterialTheme.typography.titleMedium,
                        color = PlayXColors.TextPrimary
                    )

                    DecoderPreference.entries.forEach { option ->
                        val label = when (option) {
                            DecoderPreference.HARDWARE_PREFERRED -> "Hardware MediaCodec Preferred"
                            DecoderPreference.SOFTWARE_FFMPEG_PREFERRED -> "Software FFmpeg Preferred"
                            DecoderPreference.SYSTEM_DEFAULT -> "System Default"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setDecoderPreference(option) }
                        ) {
                            RadioButton(
                                selected = state.preferences.decoderPreference == option,
                                onClick = { viewModel.setDecoderPreference(option) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = PlayXColors.PurpleBright,
                                    unselectedColor = PlayXColors.TextSecondary
                                )
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlayXColors.TextPrimary
                            )
                        }
                    }

                    val ffmpegStatus = if (state.ffmpegCapability.isOperational) {
                        "FFmpeg AAR Active (native codecs ready)"
                    } else {
                        "FFmpeg Extension: Planned (place media3-decoder-ffmpeg AAR in app/libs/)"
                    }
                    Text(
                        text = ffmpegStatus,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.ffmpegCapability.isOperational) {
                            PlayXColors.CyanBright
                        } else {
                            PlayXColors.TextSecondary
                        }
                    )
                }
            }
        }

        // Playback Toggles
        item {
            Surface(
                color = PlayXColors.SurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PlayXColors.SurfaceBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Playback Behavior",
                        style = MaterialTheme.typography.titleMedium,
                        color = PlayXColors.TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Background Audio Playback",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlayXColors.TextPrimary
                            )
                            Text(
                                text = "Keep MediaSessionService active when PlayX moves to background",
                                style = MaterialTheme.typography.labelMedium,
                                color = PlayXColors.TextSecondary
                            )
                        }
                        Switch(
                            checked = state.preferences.backgroundAudioEnabled,
                            onCheckedChange = viewModel::setBackgroundAudioEnabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PlayXColors.TextPrimary,
                                checkedTrackColor = PlayXColors.PurplePrimary
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Remember Playback Position",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlayXColors.TextPrimary
                            )
                            Text(
                                text = "Resume long videos and audio from last position",
                                style = MaterialTheme.typography.labelMedium,
                                color = PlayXColors.TextSecondary
                            )
                        }
                        Switch(
                            checked = state.preferences.resumePlaybackEnabled,
                            onCheckedChange = viewModel::setResumePlaybackEnabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PlayXColors.TextPrimary,
                                checkedTrackColor = PlayXColors.CyanSecondary
                            )
                        )
                    }
                }
            }
        }

        // Persisted SAF Folders
        item {
            Surface(
                color = PlayXColors.SurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PlayXColors.SurfaceBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Mounted SAF Folders (${state.preferences.safTreeUris.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = PlayXColors.TextPrimary
                    )
                    if (state.preferences.safTreeUris.isEmpty()) {
                        Text(
                            text = "No SAF folders mounted. Use Pick Folder in Library.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlayXColors.TextSecondary
                        )
                    } else {
                        state.preferences.safTreeUris.forEach { uriString ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uriString,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PlayXColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { viewModel.removeSafFolder(uriString) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Remove SAF folder",
                                        tint = PlayXColors.TextSecondary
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
