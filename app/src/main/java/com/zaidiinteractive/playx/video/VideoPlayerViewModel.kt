package com.zaidiinteractive.playx.video

import androidx.lifecycle.ViewModel
import com.zaidiinteractive.playx.player.MediaTrackInfo
import com.zaidiinteractive.playx.player.PlaybackController
import com.zaidiinteractive.playx.player.PlaybackSnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class VideoPlayerViewModel @Inject constructor(
    private val playbackController: PlaybackController,
    private val videoSessionContract: VideoSessionContract
) : ViewModel() {

    val playbackSnapshot: StateFlow<PlaybackSnapshot> = playbackController.snapshot
    val player = playbackController.activePlayer
    val videoConfig: StateFlow<VideoPlaybackConfig> = videoSessionContract.config

    private val _controlsLocked = MutableStateFlow(false)
    val controlsLocked: StateFlow<Boolean> = _controlsLocked.asStateFlow()

    fun togglePlayPause() = playbackController.togglePlayPause()

    fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)

    fun seekForward() = playbackController.seekBy(10_000L)

    fun seekBackward() = playbackController.seekBy(-10_000L)

    fun skipNext() = playbackController.skipToNext()

    fun skipPrevious() = playbackController.skipToPrevious()

    fun setPlaybackSpeed(speed: Float) = playbackController.setPlaybackSpeed(speed)

    fun cycleAspectMode() {
        val modes = listOf(
            VideoAspectMode.FIT,
            VideoAspectMode.FILL,
            VideoAspectMode.ZOOM
        )
        val current = videoConfig.value.aspectMode
        val nextIndex = (modes.indexOf(current) + 1) % modes.size
        videoSessionContract.updateAspectMode(modes[nextIndex])
    }

    fun toggleLockControls() {
        _controlsLocked.value = !_controlsLocked.value
    }

    fun selectTrack(track: MediaTrackInfo) = playbackController.selectTrack(track)

    fun disableSubtitles() = playbackController.disableSubtitles()

    fun clearError() = playbackController.clearError()
}
