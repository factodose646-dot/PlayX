package com.zaidiinteractive.playx.permissions

import android.Manifest
import android.os.Build

/**
 * Defines exact runtime permission sets required across Android API levels (API 26–35).
 */
object MediaPermissionPolicy {

    fun requiredMediaPermissions(): List<String> = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> listOf(
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO
        )
        else -> listOf(
            Manifest.permission.READ_EXTERNAL_STORAGE
        )
    }

    fun optionalNotificationPermission(): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.POST_NOTIFICATIONS
        } else {
            null
        }

    fun partialVisualAccessPermission(): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        } else {
            null
        }
}
