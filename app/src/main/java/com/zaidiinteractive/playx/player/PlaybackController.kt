package com.zaidiinteractive.playx.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.zaidiinteractive.playx.library.LocalMediaItem
import com.zaidiinteractive.playx.library.MediaType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class MediaTrackInfo(
    val groupIndex: Int,
    val trackIndex: Int,
    val trackType: Int,
    val label: String,
    val language: String?,
    val mimeType: String?,
    val isSelected: Boolean,
    val isSupported: Boolean
)

data class PlaybackSnapshot(
    val isConnected: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val playbackState: Int = Player.STATE_IDLE,
    val currentMediaId: String? = null,
    val currentTitle: String = "",
    val currentSubtitle: String = "",
    val currentUri: Uri? = null,
    val currentMediaType: MediaType? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val shuffleEnabled: Boolean = false,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,
    val currentIndex: Int = 0,
    val queueSize: Int = 0,
    val audioTracks: List<MediaTrackInfo> = emptyList(),
    val subtitleTracks: List<MediaTrackInfo> = emptyList(),
    val subtitlesDisabled: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Coordinates connection and playback commands against PlayXPlaybackService via Media3 MediaController.
 */
@Singleton
class PlaybackController @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _snapshot = MutableStateFlow(PlaybackSnapshot())
    val snapshot: StateFlow<PlaybackSnapshot> = _snapshot.asStateFlow()

    private val _activePlayer = MutableStateFlow<Player?>(null)
    val activePlayer: StateFlow<Player?> = _activePlayer.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var progressJob: Job? = null

    private val pendingQueueActions = mutableListOf<(MediaController) -> Unit>()

    fun connect() {
        if (controllerFuture != null) return

        val sessionToken = SessionToken(
            context,
            ComponentName(context, PlayXPlaybackService::class.java)
        )

        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future

        future.addListener(
            {
                runCatching { future.get() }.onSuccess { controller ->
                    mediaController = controller
                    _activePlayer.value = controller
                    controller.addListener(playerListener)
                    syncSnapshot(controller)
                    startProgressTicker()

                    if (pendingQueueActions.isNotEmpty()) {
                        val actions = pendingQueueActions.toList()
                        pendingQueueActions.clear()
                        actions.forEach { it(controller) }
                    }
                }.onFailure { throwable ->
                    _snapshot.value = _snapshot.value.copy(
                        isConnected = false,
                        errorMessage = throwable.localizedMessage ?: "Failed to connect playback service"
                    )
                }
            },
            MoreExecutors.directExecutor()
        )
    }

    fun playMedia(item: LocalMediaItem) {
        playQueue(listOf(item), startIndex = 0)
    }

    fun playQueue(items: List<LocalMediaItem>, startIndex: Int = 0) {
        if (items.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, items.lastIndex)

        withController { controller ->
            val mediaItems = items.map { it.toMedia3Item() }
            controller.setMediaItems(mediaItems, safeIndex, C.TIME_UNSET)
            controller.prepare()
            controller.play()
        }
    }

    fun playUri(uri: Uri, title: String, mediaType: MediaType) {
        val item = LocalMediaItem(
            id = "uri_${uri.hashCode()}",
            contentUri = uri,
            title = title,
            displayName = title,
            mimeType = null,
            durationMs = 0L,
            sizeBytes = 0L,
            bucketName = "External",
            mediaType = mediaType,
            sourceType = com.zaidiinteractive.playx.library.MediaSourceType.STORAGE_ACCESS_FRAMEWORK
        )
        playMedia(item)
    }

    fun togglePlayPause() {
        withController { controller ->
            if (controller.isPlaying) {
                controller.pause()
            } else {
                if (controller.playbackState == Player.STATE_ENDED) {
                    controller.seekTo(0L)
                }
                controller.play()
            }
        }
    }

    fun pause() {
        mediaController?.pause()
    }

    fun seekTo(positionMs: Long) {
        mediaController?.let { controller ->
            val clamped = positionMs.coerceIn(0L, controller.duration.coerceAtLeast(0L))
            controller.seekTo(clamped)
            syncSnapshot(controller)
        }
    }

    fun seekBy(deltaMs: Long) {
        mediaController?.let { controller ->
            val target = (controller.currentPosition + deltaMs).coerceIn(
                0L,
                controller.duration.coerceAtLeast(0L)
            )
            controller.seekTo(target)
            syncSnapshot(controller)
        }
    }

    fun skipToNext() {
        mediaController?.let { controller ->
            if (controller.hasNextMediaItem()) {
                controller.seekToNextMediaItem()
            }
        }
    }

    fun skipToPrevious() {
        mediaController?.let { controller ->
            if (controller.currentPosition > 3_000L || !controller.hasPreviousMediaItem()) {
                controller.seekTo(0L)
            } else {
                controller.seekToPreviousMediaItem()
            }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        mediaController?.let { controller ->
            controller.playbackParameters = PlaybackParameters(speed.coerceIn(0.25f, 3.0f))
            syncSnapshot(controller)
        }
    }

    fun cycleRepeatMode() {
        mediaController?.let { controller ->
            val next = when (controller.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
            controller.repeatMode = next
            syncSnapshot(controller)
        }
    }

    fun toggleShuffle() {
        mediaController?.let { controller ->
            controller.shuffleModeEnabled = !controller.shuffleModeEnabled
            syncSnapshot(controller)
        }
    }

    @OptIn(UnstableApi::class)
    fun selectTrack(track: MediaTrackInfo) {
        mediaController?.let { controller ->
            val group = controller.currentTracks.groups.getOrNull(track.groupIndex) ?: return
            val builder = controller.trackSelectionParameters.buildUpon()
            if (track.trackType == C.TRACK_TYPE_TEXT) {
                builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            }
            builder.setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex))
            controller.trackSelectionParameters = builder.build()
            syncSnapshot(controller)
        }
    }

    @OptIn(UnstableApi::class)
    fun disableSubtitles() {
        mediaController?.let { controller ->
            controller.trackSelectionParameters = controller.trackSelectionParameters
                .buildUpon()
                .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                .build()
            syncSnapshot(controller)
        }
    }

    fun clearError() {
        _snapshot.value = _snapshot.value.copy(errorMessage = null)
    }

    fun disconnect() {
        progressJob?.cancel()
        progressJob = null
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
        _activePlayer.value = null
        _snapshot.value = PlaybackSnapshot(isConnected = false)
    }

    private fun withController(action: (MediaController) -> Unit) {
        val current = mediaController
        if (current != null) {
            action(current)
        } else {
            pendingQueueActions += action
            connect()
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                mediaController?.let { controller ->
                    if (controller.isPlaying || controller.playbackState == Player.STATE_BUFFERING) {
                        syncSnapshot(controller)
                    }
                }
                delay(400L)
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun syncSnapshot(player: Player) {
        val currentItem = player.currentMediaItem
        val metadata = currentItem?.mediaMetadata
        val rawTitle = metadata?.title?.toString()?.takeIf { it.isNotBlank() }
            ?: currentItem?.mediaId
            ?: ""
        val rawSubtitle = metadata?.artist?.toString()?.takeIf { it.isNotBlank() }
            ?: metadata?.albumTitle?.toString()
            ?: ""

        val mediaType = metadata?.extras?.getString(EXTRA_MEDIA_TYPE)?.let { name ->
            runCatching { MediaType.valueOf(name) }.getOrNull()
        } ?: inferMediaTypeFromTracks(player.currentTracks)

        val audioTracks = extractTracks(player.currentTracks, C.TRACK_TYPE_AUDIO)
        val subtitleTracks = extractTracks(player.currentTracks, C.TRACK_TYPE_TEXT)

        _snapshot.value = PlaybackSnapshot(
            isConnected = true,
            isPlaying = player.isPlaying,
            isBuffering = player.playbackState == Player.STATE_BUFFERING,
            playbackState = player.playbackState,
            currentMediaId = currentItem?.mediaId,
            currentTitle = rawTitle,
            currentSubtitle = rawSubtitle,
            currentUri = currentItem?.localConfiguration?.uri,
            currentMediaType = mediaType,
            positionMs = player.currentPosition.coerceAtLeast(0L),
            durationMs = player.duration.coerceAtLeast(0L),
            bufferedPositionMs = player.bufferedPosition.coerceAtLeast(0L),
            playbackSpeed = player.playbackParameters.speed,
            repeatMode = player.repeatMode,
            shuffleEnabled = player.shuffleModeEnabled,
            hasNext = player.hasNextMediaItem(),
            hasPrevious = player.hasPreviousMediaItem(),
            currentIndex = player.currentMediaItemIndex,
            queueSize = player.mediaItemCount,
            audioTracks = audioTracks,
            subtitleTracks = subtitleTracks,
            subtitlesDisabled = player.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT),
            errorMessage = _snapshot.value.errorMessage
        )
    }

    private fun inferMediaTypeFromTracks(tracks: Tracks): MediaType? {
        val hasVideo = tracks.groups.any { it.type == C.TRACK_TYPE_VIDEO }
        if (hasVideo) return MediaType.VIDEO
        val hasAudio = tracks.groups.any { it.type == C.TRACK_TYPE_AUDIO }
        return if (hasAudio) MediaType.AUDIO else null
    }

    @OptIn(UnstableApi::class)
    private fun extractTracks(tracks: Tracks, targetType: Int): List<MediaTrackInfo> {
        val list = mutableListOf<MediaTrackInfo>()
        tracks.groups.forEachIndexed { groupIdx, group ->
            if (group.type == targetType) {
                for (trackIdx in 0 until group.length) {
                    val format = group.getTrackFormat(trackIdx)
                    val label = buildString {
                        append(format.label ?: format.language?.uppercase() ?: "Track ${list.size + 1}")
                        if (!format.sampleMimeType.isNullOrBlank()) {
                            append(" (${format.sampleMimeType?.substringAfter('/')?.uppercase()})")
                        }
                    }
                    list += MediaTrackInfo(
                        groupIndex = groupIdx,
                        trackIndex = trackIdx,
                        trackType = targetType,
                        label = label,
                        language = format.language,
                        mimeType = format.sampleMimeType,
                        isSelected = group.isTrackSelected(trackIdx),
                        isSupported = group.isTrackSupported(trackIdx)
                    )
                }
            }
        }
        return list
    }

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            syncSnapshot(player)
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            _snapshot.value = _snapshot.value.copy(
                isPlaying = false,
                isBuffering = false,
                errorMessage = error.localizedMessage ?: "Playback error (${error.errorCodeName})"
            )
        }
    }

    private fun LocalMediaItem.toMedia3Item(): MediaItem {
        val extras = android.os.Bundle().apply {
            putString(EXTRA_MEDIA_TYPE, mediaType.name)
        }
        val metadata = MediaMetadata.Builder()
            .setTitle(title.ifBlank { displayName })
            .setArtist(artist ?: bucketName)
            .setAlbumTitle(album)
            .setExtras(extras)
            .build()

        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(contentUri)
            .setMediaMetadata(metadata)
            .build()
    }

    companion object {
        private const val EXTRA_MEDIA_TYPE = "playx_media_type"
    }
}
