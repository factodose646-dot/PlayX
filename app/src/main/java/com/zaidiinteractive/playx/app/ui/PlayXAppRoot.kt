package com.zaidiinteractive.playx.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zaidiinteractive.playx.app.navigation.PlayXDestination
import com.zaidiinteractive.playx.app.theme.PlayXColors
import com.zaidiinteractive.playx.audio.AudioHubScreen
import com.zaidiinteractive.playx.audio.MiniPlayerBar
import com.zaidiinteractive.playx.audio.NowPlayingAudioScreen
import com.zaidiinteractive.playx.library.LibraryScreen
import com.zaidiinteractive.playx.library.MediaType
import com.zaidiinteractive.playx.player.PlaybackController
import com.zaidiinteractive.playx.playlist.PlaylistsScreen
import com.zaidiinteractive.playx.settings.SettingsScreen
import com.zaidiinteractive.playx.video.VideoPlayerScreen
import com.zaidiinteractive.playx.video.VideosScreen

private data class BottomNavTab(
    val destination: PlayXDestination,
    val label: String,
    val icon: ImageVector
)

private val BOTTOM_TABS = listOf(
    BottomNavTab(PlayXDestination.Home, "Home", Icons.Rounded.Home),
    BottomNavTab(PlayXDestination.Videos, "Videos", Icons.Rounded.VideoLibrary),
    BottomNavTab(PlayXDestination.Music, "Music", Icons.Rounded.LibraryMusic),
    BottomNavTab(PlayXDestination.Playlists, "Playlists", Icons.Rounded.PlaylistPlay),
    BottomNavTab(PlayXDestination.Settings, "Settings", Icons.Rounded.Settings)
)

@Composable
fun PlayXAppRoot(
    playbackController: PlaybackController,
    externalMediaLaunch: MediaType? = null,
    onExternalLaunchHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snapshot by playbackController.snapshot.collectAsStateWithLifecycle()

    LaunchedEffect(externalMediaLaunch) {
        if (externalMediaLaunch != null) {
            val target = if (externalMediaLaunch == MediaType.VIDEO) {
                PlayXDestination.VideoPlayer.route
            } else {
                PlayXDestination.NowPlayingAudio.route
            }
            navController.navigate(target) {
                launchSingleTop = true
            }
            onExternalLaunchHandled()
        }
    }

    val showChrome = currentRoute != PlayXDestination.VideoPlayer.route &&
        currentRoute != PlayXDestination.NowPlayingAudio.route

    fun navigateTopLevel(destination: PlayXDestination) {
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = PlayXColors.Obsidian,
        bottomBar = {
            if (showChrome) {
                Column {
                    MiniPlayerBar(
                        snapshot = snapshot,
                        onTogglePlayPause = playbackController::togglePlayPause,
                        onSkipNext = playbackController::skipToNext,
                        onOpenFullPlayer = { mediaType ->
                            val target = if (mediaType == MediaType.VIDEO) {
                                PlayXDestination.VideoPlayer.route
                            } else {
                                PlayXDestination.NowPlayingAudio.route
                            }
                            navController.navigate(target) {
                                launchSingleTop = true
                            }
                        }
                    )

                    NavigationBar(
                        containerColor = PlayXColors.Charcoal
                    ) {
                        BOTTOM_TABS.forEach { tab ->
                            val selected = currentRoute == tab.destination.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PlayXColors.CyanBright,
                                    selectedTextColor = PlayXColors.TextPrimary,
                                    indicatorColor = PlayXColors.PurpleContainer,
                                    unselectedIconColor = PlayXColors.TextSecondary,
                                    unselectedTextColor = PlayXColors.TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = PlayXDestination.Home.route
            ) {
                composable(PlayXDestination.Home.route) {
                    HomeScreen(
                        playbackSnapshot = snapshot,
                        onNavigateToVideos = { navigateTopLevel(PlayXDestination.Videos) },
                        onNavigateToMusic = { navigateTopLevel(PlayXDestination.Music) },
                        onNavigateToLibrary = {
                            navController.navigate(PlayXDestination.Library.route) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToPlaylists = { navigateTopLevel(PlayXDestination.Playlists) },
                        onNavigateToSettings = { navigateTopLevel(PlayXDestination.Settings) },
                        onOpenVideoPlayer = {
                            navController.navigate(PlayXDestination.VideoPlayer.route) {
                                launchSingleTop = true
                            }
                        },
                        onOpenAudioPlayer = {
                            navController.navigate(PlayXDestination.NowPlayingAudio.route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(PlayXDestination.Videos.route) {
                    VideosScreen(
                        onOpenVideoPlayer = {
                            navController.navigate(PlayXDestination.VideoPlayer.route) {
                                launchSingleTop = true
                            }
                        },
                        onOpenLibrary = {
                            navController.navigate(PlayXDestination.Library.route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(PlayXDestination.Music.route) {
                    AudioHubScreen(
                        onOpenNowPlaying = {
                            navController.navigate(PlayXDestination.NowPlayingAudio.route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(PlayXDestination.Library.route) {
                    LibraryScreen(
                        onOpenVideoPlayer = {
                            navController.navigate(PlayXDestination.VideoPlayer.route) {
                                launchSingleTop = true
                            }
                        },
                        onOpenAudioPlayer = {
                            navController.navigate(PlayXDestination.NowPlayingAudio.route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(PlayXDestination.Playlists.route) {
                    PlaylistsScreen(
                        onOpenVideoPlayer = {
                            navController.navigate(PlayXDestination.VideoPlayer.route) {
                                launchSingleTop = true
                            }
                        },
                        onOpenAudioPlayer = {
                            navController.navigate(PlayXDestination.NowPlayingAudio.route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(PlayXDestination.Settings.route) {
                    SettingsScreen()
                }

                composable(PlayXDestination.VideoPlayer.route) {
                    VideoPlayerScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(PlayXDestination.NowPlayingAudio.route) {
                    NowPlayingAudioScreen(
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
