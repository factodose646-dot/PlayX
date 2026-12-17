package com.zaidiinteractive.playx.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.zaidiinteractive.playx.R
import com.zaidiinteractive.playx.player.PlayXPlaybackService
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point for PlayX by ZAIDI INTERACTIVE.
 * Initializes Hilt dependency graph and registers playback notification channels.
 */
@HiltAndroidApp
class PlayXApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createPlaybackNotificationChannel()
    }

    private fun createPlaybackNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                PlayXPlaybackService.PLAYBACK_NOTIFICATION_CHANNEL_ID,
                getString(R.string.playback_notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.playback_notification_channel_description)
                setShowBadge(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }
}
