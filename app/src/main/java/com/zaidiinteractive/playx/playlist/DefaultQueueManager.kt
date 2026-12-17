package com.zaidiinteractive.playx.playlist

import androidx.media3.common.Player
import com.zaidiinteractive.playx.library.LocalMediaItem
import com.zaidiinteractive.playx.player.PlaybackController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultQueueManager @Inject constructor(
    private val playbackController: PlaybackController
) : QueueManagerContract {

    private val _queueState = MutableStateFlow(QueueState())
    override val queueState: StateFlow<QueueState> = _queueState.asStateFlow()

    override fun setQueue(items: List<LocalMediaItem>, startIndex: Int) {
        playbackController.playQueue(items, startIndex)
        _queueState.value = _queueState.value.copy(
            activeIndex = startIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
        )
    }

    override fun toggleShuffle() {
        playbackController.toggleShuffle()
        val snapshot = playbackController.snapshot.value
        _queueState.value = _queueState.value.copy(shuffleEnabled = snapshot.shuffleEnabled)
    }

    override fun cycleRepeatMode() {
        playbackController.cycleRepeatMode()
        val mapped = when (playbackController.snapshot.value.repeatMode) {
            Player.REPEAT_MODE_ONE -> RepeatMode.ONE
            Player.REPEAT_MODE_ALL -> RepeatMode.ALL
            else -> RepeatMode.OFF
        }
        _queueState.value = _queueState.value.copy(repeatMode = mapped)
    }
}
