package com.zaidiinteractive.playx.video

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaidiinteractive.playx.app.theme.PlayXColors
import com.zaidiinteractive.playx.app.ui.formatDurationMs
import com.zaidiinteractive.playx.app.ui.formatFileSize
import com.zaidiinteractive.playx.library.LibraryViewModel
import com.zaidiinteractive.playx.library.MediaType
import com.zaidiinteractive.playx.library.StorageAccessCoordinator
import com.zaidiinteractive.playx.permissions.MediaPermissionStatus
import com.zaidiinteractive.playx.permissions.PermissionsPromptCard

@Composable
fun VideosScreen(
    onOpenVideoPlayer: () -> Unit,
    onOpenLibrary: () -> Unit,
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val safFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            viewModel.onSafTreeSelected(uri)
        }
    }

    val safVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onSafDocumentsSelected(uris) { first ->
                if (first.mediaType == MediaType.VIDEO) {
                    viewModel.playVideo(first, listOf(first))
                    onOpenVideoPlayer()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PlayXColors.Obsidian)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Videos",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PlayXColors.TextPrimary
                )
                Text(
                    text = "${state.videos.size} local videos · Media3 ExoPlayer",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlayXColors.TextSecondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenLibrary) {
                    Icon(
                        imageVector = Icons.Rounded.FolderCopy,
                        contentDescription = "Open full library",
                        tint = PlayXColors.PurpleBright
                    )
                }
                IconButton(
                    onClick = {
                        safVideoLauncher.launch(StorageAccessCoordinator.SUPPORTED_MEDIA_MIME_TYPES)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.InsertDriveFile,
                        contentDescription = "Open video file",
                        tint = PlayXColors.CyanBright
                    )
                }
                IconButton(onClick = viewModel::refreshPermissionsAndLibrary) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh videos",
                        tint = PlayXColors.TextPrimary
                    )
                }
            }
        }

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = viewModel::updateSearchQuery,
            singleLine = true,
            placeholder = { Text("Search videos", color = PlayXColors.TextMuted) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = PlayXColors.TextSecondary)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PlayXColors.Charcoal,
                unfocusedContainerColor = PlayXColors.Charcoal,
                focusedBorderColor = PlayXColors.PurplePrimary,
                unfocusedBorderColor = PlayXColors.SurfaceBorder,
                focusedTextColor = PlayXColors.TextPrimary,
                unfocusedTextColor = PlayXColors.TextPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.permissionSnapshot.videoAccess != MediaPermissionStatus.GRANTED) {
                item(key = "video_permission_prompt") {
                    PermissionsPromptCard(
                        snapshot = state.permissionSnapshot,
                        onPermissionsEvaluated = viewModel::refreshPermissionsAndLibrary,
                        onAddSafFolderClick = { safFolderLauncher.launch(null) }
                    )
                }
            }

            if (state.videos.isEmpty() && !state.isRefreshing) {
                item(key = "empty_videos_screen") {
                    Surface(
                        color = PlayXColors.Charcoal,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PlayXColors.SurfaceBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "No videos available",
                                style = MaterialTheme.typography.titleMedium,
                                color = PlayXColors.TextPrimary
                            )
                            Text(
                                text = "Grant video permission or open a local video via SAF above.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlayXColors.TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(state.videos, key = { it.id }) { video ->
                    Surface(
                        color = PlayXColors.SurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PlayXColors.SurfaceBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                viewModel.playVideo(video, state.videos)
                                onOpenVideoPlayer()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(PlayXColors.PurpleContainer, PlayXColors.Charcoal)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VideoLibrary,
                                    contentDescription = null,
                                    tint = PlayXColors.PurpleBright
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = video.title.ifBlank { video.displayName },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PlayXColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val meta = buildList {
                                    if (video.durationMs > 0L) add(formatDurationMs(video.durationMs))
                                    if (video.width > 0 && video.height > 0) add("${video.width}×${video.height}")
                                    val size = formatFileSize(video.sizeBytes)
                                    if (size.isNotEmpty()) add(size)
                                    add(video.bucketName)
                                }.joinToString(" · ")
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PlayXColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play video",
                                tint = PlayXColors.CyanBright
                            )
                        }
                    }
                }
            }
        }
    }
}
