package com.zaidiinteractive.playx.app.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaidiinteractive.playx.R
import com.zaidiinteractive.playx.app.theme.PlayXColors
import com.zaidiinteractive.playx.library.LibraryViewModel
import com.zaidiinteractive.playx.library.MediaType
import com.zaidiinteractive.playx.library.StorageAccessCoordinator
import com.zaidiinteractive.playx.permissions.MediaPermissionStatus
import com.zaidiinteractive.playx.permissions.PermissionsPromptCard
import com.zaidiinteractive.playx.player.PlaybackSnapshot
import com.zaidiinteractive.playx.playlist.PlaylistViewModel

@Composable
fun HomeScreen(
    playbackSnapshot: PlaybackSnapshot,
    onNavigateToVideos: () -> Unit,
    onNavigateToMusic: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onNavigateToPlaylists: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenVideoPlayer: () -> Unit,
    onOpenAudioPlayer: () -> Unit,
    libraryViewModel: LibraryViewModel = hiltViewModel(),
    playlistViewModel: PlaylistViewModel = hiltViewModel()
) {
    val libraryState by libraryViewModel.uiState.collectAsStateWithLifecycle()
    val playlistState by playlistViewModel.uiState.collectAsStateWithLifecycle()

    val safFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            libraryViewModel.onSafTreeSelected(uri)
        }
    }

    val safFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            libraryViewModel.onSafDocumentsSelected(uris) { first ->
                if (first.mediaType == MediaType.VIDEO) {
                    libraryViewModel.playVideo(first, listOf(first))
                    onOpenVideoPlayer()
                } else {
                    libraryViewModel.playAudio(first, listOf(first))
                    onOpenAudioPlayer()
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PlayXColors.Obsidian),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = PlayXColors.TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.developer_name),
                        style = MaterialTheme.typography.labelMedium,
                        color = PlayXColors.CyanBright
                    )
                }

                IconButton(onClick = onNavigateToSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = PlayXColors.TextPrimary
                    )
                }
            }
        }

        val needsPermissionPrompt =
            libraryState.permissionSnapshot.videoAccess != MediaPermissionStatus.GRANTED ||
                libraryState.permissionSnapshot.audioAccess != MediaPermissionStatus.GRANTED

        if (needsPermissionPrompt) {
            item {
                PermissionsPromptCard(
                    snapshot = libraryState.permissionSnapshot,
                    onPermissionsEvaluated = libraryViewModel::refreshPermissionsAndLibrary,
                    onAddSafFolderClick = { safFolderLauncher.launch(null) }
                )
            }
        }

        if (playbackSnapshot.currentMediaId != null && playbackSnapshot.currentTitle.isNotBlank()) {
            item {
                Surface(
                    color = PlayXColors.PurpleContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, PlayXColors.PurplePrimary, RoundedCornerShape(16.dp))
                        .clickable {
                            if (playbackSnapshot.currentMediaType == MediaType.VIDEO) {
                                onOpenVideoPlayer()
                            } else {
                                onOpenAudioPlayer()
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(PlayXColors.PurplePrimary, PlayXColors.CyanSecondary)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = PlayXColors.TextPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Continue Playback",
                                style = MaterialTheme.typography.labelMedium,
                                color = PlayXColors.CyanBright
                            )
                            Text(
                                text = playbackSnapshot.currentTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = PlayXColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeDestinationCard(
                    title = "Videos",
                    subtitle = "${libraryState.videos.size} files",
                    icon = Icons.Rounded.VideoLibrary,
                    accent = PlayXColors.PurpleBright,
                    onClick = onNavigateToVideos,
                    modifier = Modifier.weight(1f)
                )
                HomeDestinationCard(
                    title = "Music",
                    subtitle = "${libraryState.audioTracks.size} tracks",
                    icon = Icons.Rounded.LibraryMusic,
                    accent = PlayXColors.CyanBright,
                    onClick = onNavigateToMusic,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeDestinationCard(
                    title = "Library",
                    subtitle = "${libraryState.folders.size} folders",
                    icon = Icons.Rounded.FolderCopy,
                    accent = PlayXColors.CyanBright,
                    onClick = onNavigateToLibrary,
                    modifier = Modifier.weight(1f)
                )
                HomeDestinationCard(
                    title = "Playlists",
                    subtitle = "${playlistState.playlists.size} saved",
                    icon = Icons.Rounded.PlaylistPlay,
                    accent = PlayXColors.PurpleBright,
                    onClick = onNavigateToPlaylists,
                    modifier = Modifier.weight(1f)
                )
            }
        }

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
                        text = "Quick Open (Storage Access Framework)",
                        style = MaterialTheme.typography.titleMedium,
                        color = PlayXColors.TextPrimary
                    )
                    Text(
                        text = "Play any local video or audio file directly without waiting for a full media scan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlayXColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Button(
                        onClick = {
                            safFilesLauncher.launch(StorageAccessCoordinator.SUPPORTED_MEDIA_MIME_TYPES)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PlayXColors.PurplePrimary,
                            contentColor = PlayXColors.TextPrimary
                        )
                    ) {
                        Icon(Icons.Rounded.InsertDriveFile, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Local Media File")
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDestinationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PlayXColors.SurfaceElevated,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, PlayXColors.SurfaceBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(28.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PlayXColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlayXColors.TextSecondary
                )
            }
        }
    }
}
