package com.zaidiinteractive.playx.audio

import androidx.lifecycle.ViewModel
import com.zaidiinteractive.playx.library.LibraryRepository
import com.zaidiinteractive.playx.library.LocalMediaItem
import com.zaidiinteractive.playx.player.PlaybackController
import com.zaidiinteractive.playx.player.PlaybackSnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class AudioViewModel @Inject constructor(
    private val playbackController: PlaybackController,
    private val libraryRepository: LibraryRepository,
    private val audioSessionContract: AudioSessionContract
) : ViewModel() {

    val playbackSnapshot: StateFlow<PlaybackSnapshot> = playbackController.snapshot
    val audioTracks: Flow<List<LocalMediaItem>> = libraryRepository.audioTracks
    val audioConfig: StateFlow<AudioPlaybackConfig> = audioSessionContract.config

    fun playTrack(track: LocalMediaItem, queue: List<LocalMediaItem>) {
        val startIndex = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playbackController.playQueue(queue, startIndex)
    }

    fun togglePlayPause() = playbackController.togglePlayPause()

    fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)

    fun skipNext() = playbackController.skipToNext()

    fun skipPrevious() = playbackController.skipToPrevious()

    fun toggleShuffle() = playbackController.toggleShuffle()

    fun cycleRepeatMode() = playbackController.cycleRepeatMode()

    fun cyclePlaybackSpeed() {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        val current = playbackSnapshot.value.playbackSpeed
        val idx = speeds.indexOfFirst { kotlin.math.abs(it - current) < 0.05f }
        val next = speeds[(idx + 1) % speeds.size]
        playbackController.setPlaybackSpeed(next)
    }
}
