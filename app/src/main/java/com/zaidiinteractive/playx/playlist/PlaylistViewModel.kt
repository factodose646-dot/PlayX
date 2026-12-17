package com.zaidiinteractive.playx.playlist

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaidiinteractive.playx.library.LibraryRepository
import com.zaidiinteractive.playx.library.LocalMediaItem
import com.zaidiinteractive.playx.library.MediaSourceType
import com.zaidiinteractive.playx.library.MediaType
import com.zaidiinteractive.playx.player.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlaylistUiState(
    val playlists: List<PlayXPlaylist> = emptyList(),
    val selectedPlaylist: PlayXPlaylist? = null,
    val selectedPlaylistItems: List<PlaylistEntryDetail> = emptyList(),
    val availableLibraryMedia: List<LocalMediaItem> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val libraryRepository: LibraryRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    private val selectedPlaylistId = MutableStateFlow<Long?>(null)

    private val selectedItemsFlow = selectedPlaylistId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else playlistRepository.observePlaylistItems(id)
    }

    val uiState: StateFlow<PlaylistUiState> = combine(
        playlistRepository.observePlaylists(),
        selectedPlaylistId,
        selectedItemsFlow,
        libraryRepository.audioTracks,
        libraryRepository.videos
    ) { playlists, selectedId, items, audio, videos ->
        PlaylistUiState(
            playlists = playlists,
            selectedPlaylist = playlists.firstOrNull { it.id == selectedId },
            selectedPlaylistItems = items,
            availableLibraryMedia = audio + videos
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlaylistUiState()
    )

    fun selectPlaylist(playlistId: Long?) {
        selectedPlaylistId.value = playlistId
    }

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newId = playlistRepository.createPlaylist(name)
            selectedPlaylistId.value = newId
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            if (selectedPlaylistId.value == playlistId) {
                selectedPlaylistId.value = null
            }
            playlistRepository.deletePlaylist(playlistId)
        }
    }

    fun addMediaToSelectedPlaylist(item: LocalMediaItem) {
        val playlistId = selectedPlaylistId.value ?: return
        viewModelScope.launch {
            playlistRepository.addMediaToPlaylist(playlistId, item)
        }
    }

    fun removeItemFromPlaylist(itemId: Long) {
        viewModelScope.launch {
            playlistRepository.removePlaylistItem(itemId)
        }
    }

    fun playPlaylist(
        playlistId: Long,
        startIndex: Int = 0,
        onStarted: (MediaType) -> Unit
    ) {
        viewModelScope.launch {
            val entries = playlistRepository.getPlaylistItemsOnce(playlistId)
            if (entries.isEmpty()) return@launch

            val mediaItems = entries.map { entry ->
                val type = runCatching { MediaType.valueOf(entry.mediaTypeName) }
                    .getOrDefault(MediaType.AUDIO)
                LocalMediaItem(
                    id = "pl_${entry.id}",
                    contentUri = Uri.parse(entry.mediaUri),
                    title = entry.title,
                    displayName = entry.title,
                    mimeType = null,
                    durationMs = entry.durationMs,
                    sizeBytes = 0L,
                    bucketName = entry.subtitle.ifBlank { "Playlist" },
                    mediaType = type,
                    sourceType = MediaSourceType.MEDIA_STORE,
                    artist = entry.subtitle.takeIf { it.isNotBlank() }
                )
            }
            val clampedIndex = startIndex.coerceIn(0, mediaItems.lastIndex)
            playbackController.playQueue(mediaItems, clampedIndex)
            onStarted(mediaItems[clampedIndex].mediaType)
        }
    }
}
