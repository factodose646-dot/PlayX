package com.zaidiinteractive.playx.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.zaidiinteractive.playx.library.StorageAccessCoordinator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Evaluates current runtime media, notification, and Storage Access Framework permissions.
 */
@Singleton
class StoragePermissionCoordinator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val storageAccessCoordinator: StorageAccessCoordinator
) {

    fun evaluate(): PermissionCheckSnapshot {
        val videoStatus = evaluateVideoAccess()
        val audioStatus = evaluateAudioAccess()
        val notificationsGranted = evaluateNotifications()
        val hasSaf = storageAccessCoordinator.listPersistedTreeUris().isNotEmpty()

        return PermissionCheckSnapshot(
            videoAccess = videoStatus,
            audioAccess = audioStatus,
            notificationsGranted = notificationsGranted,
            hasPersistedSafAccess = hasSaf
        )
    }

    private fun evaluateVideoAccess(): MediaPermissionStatus {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                isGranted(Manifest.permission.READ_MEDIA_VIDEO) -> MediaPermissionStatus.GRANTED
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
                    isGranted(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) ->
                    MediaPermissionStatus.PARTIAL_VISUAL_GRANTED
                else -> MediaPermissionStatus.DENIED
            }
        } else {
            if (isGranted(Manifest.permission.READ_EXTERNAL_STORAGE)) {
                MediaPermissionStatus.GRANTED
            } else {
                MediaPermissionStatus.DENIED
            }
        }
    }

    private fun evaluateAudioAccess(): MediaPermissionStatus {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return if (isGranted(permission)) {
            MediaPermissionStatus.GRANTED
        } else {
            MediaPermissionStatus.DENIED
        }
    }

    private fun evaluateNotifications(): Boolean {
        val permission = MediaPermissionPolicy.optionalNotificationPermission() ?: return true
        return isGranted(permission)
    }

    private fun isGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
