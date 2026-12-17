package com.zaidiinteractive.playx.library

import android.net.Uri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

interface LibraryRepository {
    val videos: Flow<List<LocalMediaItem>>
    val audioTracks: Flow<List<LocalMediaItem>>
    suspend fun refreshMediaStoreLibrary()
    suspend fun refreshAllSources(includeMediaStore: Boolean)
    fun persistSafFolder(uri: Uri): Result<Unit>
    suspend fun importOpenedDocument(uri: Uri): LocalMediaItem?
}

@Singleton
class DefaultLibraryRepository @Inject constructor(
    private val mediaStoreDataSource: MediaStoreDataSource,
    private val storageAccessCoordinator: StorageAccessCoordinator,
    private val safMediaScanner: SafMediaScanner
) : LibraryRepository {

    private val _videos = MutableStateFlow<List<LocalMediaItem>>(emptyList())
    override val videos: Flow<List<LocalMediaItem>> = _videos.asStateFlow()

    private val _audioTracks = MutableStateFlow<List<LocalMediaItem>>(emptyList())
    override val audioTracks: Flow<List<LocalMediaItem>> = _audioTracks.asStateFlow()

    private val manualSafItems = MutableStateFlow<List<LocalMediaItem>>(emptyList())

    override suspend fun refreshMediaStoreLibrary() {
        refreshAllSources(includeMediaStore = true)
    }

    override suspend fun refreshAllSources(includeMediaStore: Boolean) {
        val msVideos = if (includeMediaStore) {
            runCatching { mediaStoreDataSource.queryVideoCollection() }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val msAudio = if (includeMediaStore) {
            runCatching { mediaStoreDataSource.queryAudioCollection() }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val persistedUris = storageAccessCoordinator.listPersistedTreeUris()
        val safTreeItems = if (persistedUris.isNotEmpty()) {
            safMediaScanner.scanPersistedTrees(persistedUris)
        } else {
            emptyList()
        }

        val allSaf = (safTreeItems + manualSafItems.value).distinctBy { it.contentUri }
        val safVideos = allSaf.filter { it.mediaType == MediaType.VIDEO }
        val safAudio = allSaf.filter { it.mediaType == MediaType.AUDIO }

        _videos.value = (msVideos + safVideos).distinctBy { it.contentUri }
        _audioTracks.value = (msAudio + safAudio).distinctBy { it.contentUri }
    }

    override fun persistSafFolder(uri: Uri): Result<Unit> =
        storageAccessCoordinator.persistReadPermission(uri)

    override suspend fun importOpenedDocument(uri: Uri): LocalMediaItem? {
        storageAccessCoordinator.persistReadPermission(uri)
        val item = safMediaScanner.inspectDocumentUri(uri) ?: return null
        manualSafItems.value = (listOf(item) + manualSafItems.value).distinctBy { it.contentUri }
        when (item.mediaType) {
            MediaType.VIDEO -> _videos.value = (listOf(item) + _videos.value).distinctBy { it.contentUri }
            MediaType.AUDIO -> _audioTracks.value = (listOf(item) + _audioTracks.value).distinctBy { it.contentUri }
        }
        return item
    }
}
