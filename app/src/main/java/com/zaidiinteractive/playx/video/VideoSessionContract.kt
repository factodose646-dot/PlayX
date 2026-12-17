package com.zaidiinteractive.playx.video

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Contract for video-specific session state (aspect ratio, PiP readiness, hardware/software decoding).
 */
interface VideoSessionContract {
    val config: StateFlow<VideoPlaybackConfig>
    fun updateAspectMode(mode: VideoAspectMode)
}

@Singleton
class DefaultVideoSessionContract @Inject constructor() : VideoSessionContract {

    private val _config = MutableStateFlow(VideoPlaybackConfig())
    override val config: StateFlow<VideoPlaybackConfig> = _config.asStateFlow()

    override fun updateAspectMode(mode: VideoAspectMode) {
        _config.value = _config.value.copy(aspectMode = mode)
    }
}
