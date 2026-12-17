package com.zaidiinteractive.playx.player

import com.zaidiinteractive.playx.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Runtime detection bridge for the optional AndroidX Media3 FFmpeg decoder extension.
 *
 * When the compiled Media3 FFmpeg AAR is placed in app/libs/ and enabled via
 * `playx.enableFfmpegDecoder=true`, this bridge verifies class availability without
 * introducing a hard compile-time dependency on native FFmpeg binaries during Phase 1.
 */
@Singleton
class FfmpegDecoderBridge @Inject constructor() {

    data class CapabilityStatus(
        val buildFlagEnabled: Boolean,
        val libraryPresentOnClasspath: Boolean,
        val nativeLibraryAvailable: Boolean,
        val plannedExtendedCodecs: List<String> = PLANNED_EXTENDED_CODECS
    ) {
        val isOperational: Boolean
            get() = buildFlagEnabled && libraryPresentOnClasspath && nativeLibraryAvailable
    }

    fun inspectCapabilities(): CapabilityStatus {
        val clazz = runCatching {
            Class.forName(FFMPEG_LIBRARY_CLASS)
        }.getOrNull()

        val nativeAvailable = if (clazz != null) {
            runCatching {
                val method = clazz.getMethod("isAvailable")
                (method.invoke(null) as? Boolean) == true
            }.getOrDefault(false)
        } else {
            false
        }

        return CapabilityStatus(
            buildFlagEnabled = BuildConfig.FFMPEG_DECODER_ENABLED,
            libraryPresentOnClasspath = clazz != null,
            nativeLibraryAvailable = nativeAvailable
        )
    }

    companion object {
        private const val FFMPEG_LIBRARY_CLASS = "androidx.media3.decoder.ffmpeg.FfmpegLibrary"

        val PLANNED_EXTENDED_CODECS = listOf(
            "audio/ac3",
            "audio/eac3",
            "audio/vnd.dts",
            "audio/vnd.dts.hd",
            "audio/true-hd",
            "audio/alac",
            "audio/flac",
            "audio/vorbis",
            "audio/opus"
        )
    }
}
