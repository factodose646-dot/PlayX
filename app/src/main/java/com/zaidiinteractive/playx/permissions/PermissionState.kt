package com.zaidiinteractive.playx.permissions

enum class MediaPermissionStatus {
    GRANTED,
    PARTIAL_VISUAL_GRANTED,
    DENIED
}

data class PermissionCheckSnapshot(
    val videoAccess: MediaPermissionStatus = MediaPermissionStatus.DENIED,
    val audioAccess: MediaPermissionStatus = MediaPermissionStatus.DENIED,
    val notificationsGranted: Boolean = false,
    val hasPersistedSafAccess: Boolean = false
) {
    val canBrowseLibrary: Boolean
        get() = videoAccess != MediaPermissionStatus.DENIED ||
            audioAccess != MediaPermissionStatus.DENIED ||
            hasPersistedSafAccess
}
