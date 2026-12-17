package com.zaidiinteractive.playx.library

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.zaidiinteractive.playx.app.di.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads local media files from Storage Access Framework (SAF) document trees and single-file URIs.
 */
@Singleton
class SafMediaScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {

    suspend fun scanPersistedTrees(treeUris: List<Uri>): List<LocalMediaItem> =
        withContext(ioDispatcher) {
            val collected = mutableListOf<LocalMediaItem>()
            treeUris.forEach { treeUri ->
                runCatching {
                    val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
                    scanDirectoryRecursive(
                        treeUri = treeUri,
                        parentDocId = rootDocId,
                        folderLabel = rootDocId.substringAfterLast(':').ifBlank { "SAF Folder" },
                        depth = 0,
                        out = collected
                    )
                }
            }
            collected
        }

    suspend fun inspectDocumentUri(uri: Uri): LocalMediaItem? = withContext(ioDispatcher) {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri)
        val mediaType = classifyMimeType(mimeType, uri.toString()) ?: return@withContext null

        var displayName = uri.lastPathSegment ?: "Media Item"
        var sizeBytes = 0L

        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                    if (sizeIdx >= 0) sizeBytes = cursor.getLong(sizeIdx)
                }
            }

        val durationMs = extractDurationMs(uri)

        LocalMediaItem(
            id = "saf_doc_${uri.toString().hashCode()}",
            contentUri = uri,
            title = displayName.substringBeforeLast('.').ifBlank { displayName },
            displayName = displayName,
            mimeType = mimeType,
            durationMs = durationMs,
            sizeBytes = sizeBytes,
            bucketName = "Opened Files",
            mediaType = mediaType,
            sourceType = MediaSourceType.STORAGE_ACCESS_FRAMEWORK
        )
    }

    private fun scanDirectoryRecursive(
        treeUri: Uri,
        parentDocId: String,
        folderLabel: String,
        depth: Int,
        out: MutableList<LocalMediaItem>
    ) {
        if (depth > MAX_SCAN_DEPTH) return

        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE
        )

        context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE)

            while (cursor.moveToNext()) {
                val docId = cursor.getString(idCol) ?: continue
                val displayName = cursor.getString(nameCol) ?: "Unknown"
                val mimeType = cursor.getString(mimeCol)
                val sizeBytes = cursor.getLong(sizeCol)

                if (mimeType == DocumentsContract.Document.MIME_TYPE_DIR) {
                    scanDirectoryRecursive(
                        treeUri = treeUri,
                        parentDocId = docId,
                        folderLabel = displayName,
                        depth = depth + 1,
                        out = out
                    )
                } else {
                    val mediaType = classifyMimeType(mimeType, displayName) ?: continue
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    out += LocalMediaItem(
                        id = "saf_${docUri.toString().hashCode()}",
                        contentUri = docUri,
                        title = displayName.substringBeforeLast('.').ifBlank { displayName },
                        displayName = displayName,
                        mimeType = mimeType,
                        durationMs = 0L,
                        sizeBytes = sizeBytes,
                        bucketName = folderLabel,
                        mediaType = mediaType,
                        sourceType = MediaSourceType.STORAGE_ACCESS_FRAMEWORK
                    )
                }
            }
        }
    }

    private fun extractDurationMs(uri: Uri): Long = runCatching {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        } finally {
            retriever.release()
        }
    }.getOrDefault(0L)

    private fun classifyMimeType(mimeType: String?, fileName: String): MediaType? {
        if (mimeType != null) {
            if (mimeType.startsWith("video/")) return MediaType.VIDEO
            if (mimeType.startsWith("audio/") || mimeType == "application/ogg") return MediaType.AUDIO
            if (mimeType == "application/x-matroska") return MediaType.VIDEO
        }
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "mp4", "mkv", "webm", "avi", "mov", "m4v", "ts", "3gp", "flv" -> MediaType.VIDEO
            "mp3", "flac", "aac", "ogg", "opus", "wav", "m4a", "alac", "wma" -> MediaType.AUDIO
            else -> null
        }
    }

    private companion object {
        const val MAX_SCAN_DEPTH = 4
    }
}
