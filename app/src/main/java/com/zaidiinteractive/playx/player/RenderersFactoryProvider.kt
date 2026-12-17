package com.zaidiinteractive.playx.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.RenderersFactory
import com.zaidiinteractive.playx.settings.DecoderPreference
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides configured Media3 RenderersFactory instances supporting standard MediaCodec
 * hardware decoding as well as optional FFmpeg extension renderers.
 */
@Singleton
class RenderersFactoryProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ffmpegDecoderBridge: FfmpegDecoderBridge
) {

    @OptIn(UnstableApi::class)
    fun create(decoderPreference: DecoderPreference): RenderersFactory {
        val ffmpegReady = ffmpegDecoderBridge.inspectCapabilities().isOperational

        val extensionMode = when {
            !ffmpegReady -> DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF
            decoderPreference == DecoderPreference.SOFTWARE_FFMPEG_PREFERRED ->
                DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
            decoderPreference == DecoderPreference.HARDWARE_PREFERRED ->
                DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON
            else -> DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF
        }

        return DefaultRenderersFactory(context)
            .setExtensionRendererMode(extensionMode)
            .setEnableDecoderFallback(true)
    }
}
