package com.zaidiinteractive.playx.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaidiinteractive.playx.BuildConfig
import com.zaidiinteractive.playx.R
import com.zaidiinteractive.playx.app.theme.PlayXColors

/**
 * Phase 1 branded foundation shell.
 * Displays PlayX and ZAIDI INTERACTIVE identity while full library and playback UIs are built in later phases.
 */
@Composable
fun PlayXFoundationScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PlayXColors.Obsidian,
                        PlayXColors.Charcoal,
                        PlayXColors.Obsidian
                    )
                )
            )
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                PlayXColors.PurplePrimary,
                                PlayXColors.CyanSecondary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.app_name),
                    tint = PlayXColors.TextPrimary,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = PlayXColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.developer_name),
                style = MaterialTheme.typography.labelMedium,
                color = PlayXColors.CyanBright,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                color = PlayXColors.SurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = PlayXColors.SurfaceBorder,
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Architecture Foundation Ready",
                        style = MaterialTheme.typography.titleMedium,
                        color = PlayXColors.TextPrimary
                    )
                    Text(
                        text = "Media3 ExoPlayer • MediaSessionService • MediaStore & SAF • FFmpeg Extension Hook",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlayXColors.TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Build ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PlayXColors.PurpleBright,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (BuildConfig.FFMPEG_DECODER_ENABLED) "FFmpeg: Enabled" else "FFmpeg: Planned",
                            style = MaterialTheme.typography.labelMedium,
                            color = PlayXColors.CyanBright
                        )
                    }
                }
            }
        }
    }
}
