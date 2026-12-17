package com.zaidiinteractive.playx.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaidiinteractive.playx.permissions.MediaPermissionStatus
import com.zaidiinteractive.playx.permissions.PermissionCheckSnapshot
import com.zaidiinteractive.playx.permissions.StoragePermissionCoordinator
import com.zaidiinteractive.playx.player.PlaybackController
import com.zaidiinteractive.playx.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LibraryFilterTab {
    VIDEOS,
    AUDIO,
    FOLDERS
}

data class LibraryUiState(
    val selectedTab: LibraryFilterTab = LibraryFilterTab.VIDEOS,
    val searchQuery: String = "",
    val selectedFolder: String? = null,
    val videos: List<LocalMediaItem> = emptyList(),
    val audioTracks: List<LocalMediaItem> = emptyList(),
    val folders: List<MediaFolder> = emptyList(),
    val permissionSnapshot: PermissionCheckSnapshot = PermissionCheckSnapshot(),
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val libraryRepository: LibraryRepository,
    private val storagePermissionCoordinator: StoragePermissionCoordinator,
    private val settingsRepository: SettingsRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    private val selectedTab = MutableStateFlow(LibraryFilterTab.VIDEOS)
    private val searchQuery = MutableStateFlow("")
    private val selectedFolder = MutableStateFlow<String?>(null)
    private val permissionSnapshot = MutableStateFlow(storagePermissionCoordinator.evaluate())
    private val isRefreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LibraryUiState> = combine(
        libraryRepository.videos,
        libraryRepository.audioTracks,
        selectedTab,
        searchQuery,
        selectedFolder
    ) { videos, audio, tab, query, folder ->
        val normalizedQuery = query.trim().lowercase()

        val filteredVideos = videos.filter { item ->
            val matchesQuery = normalizedQuery.isBlank() ||
                item.title.lowercase().contains(normalizedQuery) ||
                item.displayName.lowercase().contains(normalizedQuery)
            val matchesFolder = folder == null || item.bucketName == folder
            matchesQuery && matchesFolder
        }

        val filteredAudio = audio.filter { item ->
            val matchesQuery = normalizedQuery.isBlank() ||
                item.title.lowercase().contains(normalizedQuery) ||
                (item.artist?.lowercase()?.contains(normalizedQuery) == true)
            val matchesFolder = folder == null || item.bucketName == folder
            matchesQuery && matchesFolder
        }

        val folderGroups = (videos + audio)
            .groupBy { it.bucketName }
            .map { (name, items) ->
                MediaFolder(
                    id = name,
                    name = name,
                    relativePath = null,
                    itemCount = items.size,
                    mediaType = items.first().mediaType
                )
            }
            .sortedBy { it.name.lowercase() }

        LibraryUiState(
            selectedTab = tab,
            searchQuery = query,
            selectedFolder = folder,
            videos = filteredVideos,
            audioTracks = filteredAudio,
            folders = folderGroups
        )
    }.combine(permissionSnapshot) { state, perms ->
        state.copy(permissionSnapshot = perms)
    }.combine(isRefreshing) { state, refreshing ->
        state.copy(isRefreshing = refreshing)
    }.combine(errorMessage) { state, error ->
        state.copy(errorMessage = error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LibraryUiState()
    )

    init {
        refreshPermissionsAndLibrary()
    }

    fun refreshPermissionsAndLibrary() {
        val perms = storagePermissionCoordinator.evaluate()
        permissionSnapshot.value = perms

        viewModelScope.launch {
            isRefreshing.value = true
            errorMessage.value = null
            val hasMediaStore = perms.videoAccess != MediaPermissionStatus.DENIED ||
                perms.audioAccess != MediaPermissionStatus.DENIED
            runCatching {
                libraryRepository.refreshAllSources(includeMediaStore = hasMediaStore)
            }.onFailure { err ->
                errorMessage.value = err.localizedMessage ?: "Unable to scan local media"
            }
            isRefreshing.value = false
        }
    }

    fun selectTab(tab: LibraryFilterTab) {
        selectedTab.value = tab
        if (tab != LibraryFilterTab.FOLDERS) {
            selectedFolder.value = null
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun openFolder(folderName: String?) {
        selectedFolder.value = folderName
    }

    fun onSafTreeSelected(uri: Uri) {
        viewModelScope.launch {
            libraryRepository.persistSafFolder(uri)
            settingsRepository.addSafTreeUri(uri.toString())
            refreshPermissionsAndLibrary()
        }
    }

    fun onSafDocumentsSelected(uris: List<Uri>, onPlayFirst: (LocalMediaItem) -> Unit) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val imported = uris.mapNotNull { libraryRepository.importOpenedDocument(it) }
            imported.firstOrNull()?.let { first ->
                onPlayFirst(first)
            }
        }
    }

    fun playVideo(item: LocalMediaItem, queue: List<LocalMediaItem>) {
        val index = queue.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
        playbackController.playQueue(queue.ifEmpty { listOf(item) }, index)
    }

    fun playAudio(item: LocalMediaItem, queue: List<LocalMediaItem>) {
        val index = queue.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
        playbackController.playQueue(queue.ifEmpty { listOf(item) }, index)
    }
}
