package com.zaidiinteractive.playx.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun `formatDurationMs formats minutes and hours accurately`() {
        assertEquals("0:00", formatDurationMs(0L))
        assertEquals("1:05", formatDurationMs(65_000L))
        assertEquals("1:01:05", formatDurationMs(3_665_000L))
    }

    @Test
    fun `formatFileSize formats KB MB and GB`() {
        assertEquals("", formatFileSize(0L))
        assertEquals("512 KB", formatFileSize(512L * 1024L))
        assertEquals("2.5 MB", formatFileSize((2.5 * 1024 * 1024).toLong()))
    }
}
