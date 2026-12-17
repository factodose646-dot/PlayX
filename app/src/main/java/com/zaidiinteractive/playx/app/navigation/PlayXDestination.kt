package com.zaidiinteractive.playx.app.navigation

/**
 * Top-level navigation destinations for PlayX.
 */
sealed class PlayXDestination(val route: String) {
    data object Home : PlayXDestination("home")
    data object Videos : PlayXDestination("videos")
    data object Music : PlayXDestination("music")
    data object Library : PlayXDestination("library")
    data object Playlists : PlayXDestination("playlists")
    data object Settings : PlayXDestination("settings")
    data object VideoPlayer : PlayXDestination("video_player")
    data object NowPlayingAudio : PlayXDestination("now_playing_audio")
}
