package com.zaidiinteractive.playx.video

/**
 * Video playback configuration contracts reserved for Phase 2+ video engine features.
 */
enum class VideoAspectMode {
    FIT,
    FILL,
    ZOOM,
    FIXED_WIDTH,
    FIXED_HEIGHT
}

data class VideoPlaybackConfig(
    val aspectMode: VideoAspectMode = VideoAspectMode.FIT,
    val enableHardwareAcceleration: Boolean = true,
    val enablePictureInPicture: Boolean = true,
    val defaultPlaybackSpeed: Float = 1.0f,
    val rememberLastPosition: Boolean = true
)
