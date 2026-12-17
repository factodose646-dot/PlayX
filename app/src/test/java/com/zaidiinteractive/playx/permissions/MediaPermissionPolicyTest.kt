package com.zaidiinteractive.playx.permissions

import org.junit.Assert.assertTrue
import org.junit.Test

class MediaPermissionPolicyTest {

    @Test
    fun `requiredMediaPermissions returns at least one storage or media permission`() {
        val permissions = MediaPermissionPolicy.requiredMediaPermissions()
        assertTrue(permissions.isNotEmpty())
    }
}
