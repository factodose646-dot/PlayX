package com.zaidiinteractive.playx.playlist

import com.zaidiinteractive.playx.library.LocalMediaItem
import kotlinx.coroutines.flow.StateFlow

/**
 * Contract for managing active audio/video playback queues across MediaSessionService and UI layers.
 */
interface QueueManagerContract {
    val queueState: StateFlow<QueueState>
    fun setQueue(items: List<LocalMediaItem>, startIndex: Int = 0)
    fun toggleShuffle()
    fun cycleRepeatMode()
}
