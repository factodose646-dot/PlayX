package com.zaidiinteractive.playx.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.zaidiinteractive.playx.settings.DecoderPreference
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Unified Media3 ExoPlayer factory serving both video and background audio sessions.
 */
@Singleton
class ExoPlayerFactory @Inject constructor(
    @ApplicationContext private val context: Context,
    private val renderersFactoryProvider: RenderersFactoryProvider
) {

    @OptIn(UnstableApi::class)
    fun createPlayer(
        decoderPreference: DecoderPreference = DecoderPreference.HARDWARE_PREFERRED,
        contentType: Int = C.AUDIO_CONTENT_TYPE_MOVIE
    ): ExoPlayer {
        val renderersFactory = renderersFactoryProvider.create(decoderPreference)
        val trackSelector = DefaultTrackSelector(context)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(contentType)
            .build()

        return ExoPlayer.Builder(context, renderersFactory)
            .setTrackSelector(trackSelector)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
    }
}
