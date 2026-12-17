package com.zaidiinteractive.playx.library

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.zaidiinteractive.playx.permissions.MediaPermissionStatus
import com.zaidiinteractive.playx.permissions.PermissionsPromptCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onOpenVideoPlayer: () -> Unit,
    onOpenAudioPlayer: () -> Unit,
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

    val safFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onSafDocumentsSelected(uris) { firstItem ->
                if (firstItem.mediaType == MediaType.VIDEO) {
                    viewModel.playVideo(firstItem, listOf(firstItem))
                    onOpenVideoPlayer()
                } else {
                    viewModel.playAudio(firstItem, listOf(firstItem))
                    onOpenAudioPlayer()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PlayXColors.Obsidian)
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "PlayX Library",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PlayXColors.TextPrimary
                )
                Text(
                    text = "ZAIDI INTERACTIVE",
                    style = MaterialTheme.typography.labelMedium,
                    color = PlayXColors.CyanBright
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        safFilesLauncher.launch(StorageAccessCoordinator.SUPPORTED_MEDIA_MIME_TYPES)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.InsertDriveFile,
                        contentDescription = "Open media file via SAF",
                        tint = PlayXColors.CyanBright
                    )
                }
                IconButton(onClick = { safFolderLauncher.launch(null) }) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = "Mount folder via SAF",
                        tint = PlayXColors.PurpleBright
                    )
                }
                IconButton(onClick = { viewModel.refreshPermissionsAndLibrary() }) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Rescan library",
                        tint = PlayXColors.TextPrimary
                    )
                }
            }
        }

        // Search Field
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = viewModel::updateSearchQuery,
            singleLine = true,
            placeholder = {
                Text(
                    text = "Search videos, tracks, or folders",
                    color = PlayXColors.TextMuted
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = PlayXColors.TextSecondary
                )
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

        Spacer(modifier = Modifier.height(12.dp))

        // Filter Tabs
        val tabs = LibraryFilterTab.entries
        SecondaryTabRow(
            selectedTabIndex = tabs.indexOf(state.selectedTab),
            containerColor = PlayXColors.Obsidian,
            contentColor = PlayXColors.TextPrimary
        ) {
            tabs.forEach { tab ->
                val label = when (tab) {
                    LibraryFilterTab.VIDEOS -> "Videos (${state.videos.size})"
                    LibraryFilterTab.AUDIO -> "Audio (${state.audioTracks.size})"
                    LibraryFilterTab.FOLDERS -> "Folders (${state.folders.size})"
                }
                Tab(
                    selected = state.selectedTab == tab,
                    onClick = { viewModel.selectTab(tab) },
                    text = {
                        Text(
                            text = label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (state.selectedTab == tab) {
                                PlayXColors.TextPrimary
                            } else {
                                PlayXColors.TextSecondary
                            }
                        )
                    }
                )
            }
        }

        if (state.isRefreshing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = PlayXColors.CyanBright,
                    strokeWidth = 2.5.dp
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val needsPermissionPrompt =
                state.permissionSnapshot.videoAccess != MediaPermissionStatus.GRANTED ||
                    state.permissionSnapshot.audioAccess != MediaPermissionStatus.GRANTED

            if (needsPermissionPrompt) {
                item(key = "permission_prompt") {
                    PermissionsPromptCard(
                        snapshot = state.permissionSnapshot,
                        onPermissionsEvaluated = viewModel::refreshPermissionsAndLibrary,
                        onAddSafFolderClick = { safFolderLauncher.launch(null) }
                    )
                }
            }

            if (state.selectedFolder != null) {
                item(key = "folder_breadcrumb") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { viewModel.openFolder(null) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to folders",
                                tint = PlayXColors.CyanBright
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = state.selectedFolder.orEmpty(),
                                color = PlayXColors.CyanBright
                            )
                        }
                    }
                }
            }

            when (state.selectedTab) {
                LibraryFilterTab.VIDEOS -> {
                    if (state.videos.isEmpty() && !state.isRefreshing) {
                        item(key = "empty_videos") {
                            EmptyLibraryNotice(
                                title = "No local videos found",
                                subtitle = "Grant media access or open a video file/folder via SAF above."
                            )
                        }
                    } else {
                        items(state.videos, key = { it.id }) { video ->
                            MediaLibraryRow(
                                item = video,
                                onClick = {
                                    viewModel.playVideo(video, state.videos)
                                    onOpenVideoPlayer()
                                }
                            )
                        }
                    }
                }

                LibraryFilterTab.AUDIO -> {
                    if (state.audioTracks.isEmpty() && !state.isRefreshing) {
                        item(key = "empty_audio") {
                            EmptyLibraryNotice(
                                title = "No local audio tracks found",
                                subtitle = "Grant audio permission or mount a music folder via SAF."
                            )
                        }
                    } else {
                        items(state.audioTracks, key = { it.id }) { track ->
                            MediaLibraryRow(
                                item = track,
                                onClick = {
                                    viewModel.playAudio(track, state.audioTracks)
                                    onOpenAudioPlayer()
                                }
                            )
                        }
                    }
                }

                LibraryFilterTab.FOLDERS -> {
                    if (state.selectedFolder == null) {
                        items(state.folders, key = { it.id }) { folder ->
                            Surface(
                                color = PlayXColors.SurfaceElevated,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, PlayXColors.SurfaceBorder, RoundedCornerShape(14.dp))
                                    .clickable { viewModel.openFolder(folder.name) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FolderOpen,
                                        contentDescription = null,
                                        tint = PlayXColors.PurpleBright
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = folder.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PlayXColors.TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${folder.itemCount} items",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PlayXColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        val combined = state.videos + state.audioTracks
                        items(combined, key = { it.id }) { item ->
                            MediaLibraryRow(
                                item = item,
                                onClick = {
                                    if (item.mediaType == MediaType.VIDEO) {
                                        viewModel.playVideo(item, state.videos)
                                        onOpenVideoPlayer()
                                    } else {
                                        viewModel.playAudio(item, state.audioTracks)
                                        onOpenAudioPlayer()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaLibraryRow(
    item: LocalMediaItem,
    onClick: () -> Unit
) {
    Surface(
        color = PlayXColors.SurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PlayXColors.SurfaceBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = if (item.mediaType == MediaType.VIDEO) {
                                listOf(PlayXColors.PurpleContainer, PlayXColors.Charcoal)
                            } else {
                                listOf(PlayXColors.CyanContainer, PlayXColors.Charcoal)
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.mediaType == MediaType.VIDEO) {
                        Icons.Rounded.VideoLibrary
                    } else {
                        Icons.Rounded.MusicNote
                    },
                    contentDescription = null,
                    tint = if (item.mediaType == MediaType.VIDEO) {
                        PlayXColors.PurpleBright
                    } else {
                        PlayXColors.CyanBright
                    }
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title.ifBlank { item.displayName },
                    style = MaterialTheme.typography.titleMedium,
                    color = PlayXColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val metaParts = buildList {
                    if (item.durationMs > 0L) add(formatDurationMs(item.durationMs))
                    if (item.mediaType == MediaType.VIDEO && item.width > 0 && item.height > 0) {
                        add("${item.width}×${item.height}")
                    }
                    if (!item.artist.isNullOrBlank()) add(item.artist)
                    val sizeText = formatFileSize(item.sizeBytes)
                    if (sizeText.isNotEmpty()) add(sizeText)
                }

                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts.joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlayXColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Play",
                tint = PlayXColors.TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyLibraryNotice(
    title: String,
    subtitle: String
) {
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
