package com.zaidiinteractive.playx.playlist

import com.zaidiinteractive.playx.library.LocalMediaItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class PlaylistEntryDetail(
    val id: Long,
    val playlistId: Long,
    val mediaUri: String,
    val title: String,
    val mediaTypeName: String,
    val subtitle: String,
    val durationMs: Long,
    val sortOrder: Int
)

interface PlaylistRepository {
    fun observePlaylists(): Flow<List<PlayXPlaylist>>
    fun observePlaylistItems(playlistId: Long): Flow<List<PlaylistEntryDetail>>
    suspend fun getPlaylistItemsOnce(playlistId: Long): List<PlaylistEntryDetail>
    suspend fun createPlaylist(name: String): Long
    suspend fun addMediaToPlaylist(playlistId: Long, item: LocalMediaItem)
    suspend fun removePlaylistItem(itemId: Long)
    suspend fun deletePlaylist(playlistId: Long)
}

@Singleton
class RoomPlaylistRepository @Inject constructor(
    private val playlistDao: PlaylistDao
) : PlaylistRepository {

    override fun observePlaylists(): Flow<List<PlayXPlaylist>> =
        playlistDao.observePlaylistsWithCount().map { tuples ->
            tuples.map { tuple ->
                PlayXPlaylist(
                    id = tuple.id,
                    name = tuple.name,
                    createdAtEpochMs = tuple.createdAtEpochMs,
                    itemCount = tuple.itemCount
                )
            }
        }

    override fun observePlaylistItems(playlistId: Long): Flow<List<PlaylistEntryDetail>> =
        playlistDao.observePlaylistItems(playlistId).map { entities ->
            entities.map { it.toDetail() }
        }

    override suspend fun getPlaylistItemsOnce(playlistId: Long): List<PlaylistEntryDetail> =
        playlistDao.getPlaylistItemsOnce(playlistId).map { it.toDetail() }

    override suspend fun createPlaylist(name: String): Long =
        playlistDao.insertPlaylist(
            PlayXPlaylistEntity(
                name = name.trim(),
                createdAtEpochMs = System.currentTimeMillis()
            )
        )

    override suspend fun addMediaToPlaylist(playlistId: Long, item: LocalMediaItem) {
        val nextOrder = playlistDao.nextSortOrder(playlistId)
        playlistDao.insertPlaylistItem(
            PlaylistItemEntity(
                playlistId = playlistId,
                mediaUri = item.contentUri.toString(),
                title = item.title.ifBlank { item.displayName },
                mediaTypeName = item.mediaType.name,
                subtitle = item.artist ?: item.bucketName,
                durationMs = item.durationMs,
                sortOrder = nextOrder
            )
        )
    }

    override suspend fun removePlaylistItem(itemId: Long) {
        playlistDao.deletePlaylistItem(itemId)
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        playlistDao.deletePlaylist(playlistId)
    }

    private fun PlaylistItemEntity.toDetail() = PlaylistEntryDetail(
        id = id,
        playlistId = playlistId,
        mediaUri = mediaUri,
        title = title,
        mediaTypeName = mediaTypeName,
        subtitle = subtitle,
        durationMs = durationMs,
        sortOrder = sortOrder
    )
}
