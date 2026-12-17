package com.zaidiinteractive.playx.library

import android.net.Uri

enum class MediaType {
    VIDEO,
    AUDIO
}

enum class MediaSourceType {
    MEDIA_STORE,
    STORAGE_ACCESS_FRAMEWORK
}

data class LocalMediaItem(
    val id: String,
    val contentUri: Uri,
    val title: String,
    val displayName: String,
    val mimeType: String?,
    val durationMs: Long,
    val sizeBytes: Long,
    val bucketName: String,
    val mediaType: MediaType,
    val sourceType: MediaSourceType,
    val artist: String? = null,
    val album: String? = null,
    val width: Int = 0,
    val height: Int = 0,
    val dateAddedSeconds: Long = 0L
)

data class MediaFolder(
    val id: String,
    val name: String,
    val relativePath: String?,
    val itemCount: Int,
    val mediaType: MediaType
)
