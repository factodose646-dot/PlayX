package com.zaidiinteractive.playx.playlist

enum class RepeatMode {
    OFF,
    ONE,
    ALL
}

data class PlayXPlaylist(
    val id: Long = 0L,
    val name: String,
    val createdAtEpochMs: Long,
    val itemCount: Int = 0
)

data class PlaylistEntry(
    val id: Long = 0L,
    val playlistId: Long,
    val mediaUri: String,
    val title: String,
    val sortOrder: Int
)

data class QueueState(
    val activePlaylistId: Long? = null,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val activeIndex: Int = 0
)
