package com.zaidiinteractive.playx.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.zaidiinteractive.playx.app.theme.PlayXTheme
import com.zaidiinteractive.playx.app.ui.PlayXAppRoot
import com.zaidiinteractive.playx.library.MediaType
import com.zaidiinteractive.playx.player.PlaybackController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Single-activity host for PlayX.
 * Connects to PlayXPlaybackService via PlaybackController and routes external VIEW intents.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var playbackController: PlaybackController

    private var externalMediaLaunch by mutableStateOf<MediaType?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        playbackController.connect()
        handleIncomingIntent(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            PlayXTheme {
                PlayXAppRoot(
                    playbackController = playbackController,
                    externalMediaLaunch = externalMediaLaunch,
                    onExternalLaunchHandled = { externalMediaLaunch = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        playbackController.connect()
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        val uri = intent.data ?: return
        val mime = intent.type ?: contentResolver.getType(uri)
        val mediaType = if (mime?.startsWith("audio/") == true) MediaType.AUDIO else MediaType.VIDEO
        val title = uri.lastPathSegment ?: "External Media"
        playbackController.playUri(uri = uri, title = title, mediaType = mediaType)
        externalMediaLaunch = mediaType
    }
}
