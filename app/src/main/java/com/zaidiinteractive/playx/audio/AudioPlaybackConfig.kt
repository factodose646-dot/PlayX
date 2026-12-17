package com.zaidiinteractive.playx.audio

/**
 * Audio engine configuration contracts for background playback, gapless transitions, and DSP planning.
 */
data class AudioPlaybackConfig(
    val gaplessPlaybackEnabled: Boolean = true,
    val handleBecomingNoisy: Boolean = true,
    val pauseOnAudioFocusLoss: Boolean = true,
    val duckOnTransientFocusLoss: Boolean = true,
    val audioOffloadPreferred: Boolean = false
)
