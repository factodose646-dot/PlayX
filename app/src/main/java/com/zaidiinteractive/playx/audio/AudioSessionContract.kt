package com.zaidiinteractive.playx.audio

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Contract for background audio session policies (gapless mode, audio focus, equalizer hooks).
 */
interface AudioSessionContract {
    val config: StateFlow<AudioPlaybackConfig>
    fun updateConfig(transform: (AudioPlaybackConfig) -> AudioPlaybackConfig)
}

@Singleton
class DefaultAudioSessionContract @Inject constructor() : AudioSessionContract {

    private val _config = MutableStateFlow(AudioPlaybackConfig())
    override val config: StateFlow<AudioPlaybackConfig> = _config.asStateFlow()

    override fun updateConfig(transform: (AudioPlaybackConfig) -> AudioPlaybackConfig) {
        _config.value = transform(_config.value)
    }
}
