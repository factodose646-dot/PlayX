package com.zaidiinteractive.playx.settings

data class PlayXPreferences(
    val decoderPreference: DecoderPreference = DecoderPreference.HARDWARE_PREFERRED,
    val backgroundAudioEnabled: Boolean = true,
    val resumePlaybackEnabled: Boolean = true,
    val safTreeUris: Set<String> = emptySet()
)
