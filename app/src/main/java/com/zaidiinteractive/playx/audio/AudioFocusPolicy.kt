package com.zaidiinteractive.playx.audio

import androidx.media3.common.AudioAttributes
import androidx.media3.common.C

/**
 * Centralizes Android AudioAttributes and focus expectations for PlayX background audio playback.
 */
object AudioFocusPolicy {

    fun musicAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

    fun movieAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
}
