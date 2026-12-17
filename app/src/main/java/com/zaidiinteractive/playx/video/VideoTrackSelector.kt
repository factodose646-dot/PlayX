package com.zaidiinteractive.playx.video

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Foundation track selector factory for video multi-audio and subtitle stream preferences.
 */
@Singleton
class VideoTrackSelector @Inject constructor(
    @ApplicationContext private val context: Context
) {

    @OptIn(UnstableApi::class)
    fun buildDefault(
        preferredAudioLanguage: String? = null,
        preferredSubtitleLanguage: String? = null
    ): DefaultTrackSelector {
        return DefaultTrackSelector(context).apply {
            parameters = buildUponParameters()
                .apply {
                    if (!preferredAudioLanguage.isNullOrBlank()) {
                        setPreferredAudioLanguage(preferredAudioLanguage)
                    }
                    if (!preferredSubtitleLanguage.isNullOrBlank()) {
                        setPreferredTextLanguage(preferredSubtitleLanguage)
                    }
                }
                .build()
        }
    }
}
