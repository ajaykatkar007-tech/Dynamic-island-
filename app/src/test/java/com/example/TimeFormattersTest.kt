package com.example

import com.example.utils.TimeFormatters
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormattersTest {

    @Test
    fun `formats minutes and seconds accurately`() {
        assertEquals("00:00", TimeFormatters.formatDurationMs(0L))
        assertEquals("01:05", TimeFormatters.formatDurationMs(65_000L))
        assertEquals("1:01:05", TimeFormatters.formatDurationMs(3_665_000L))
    }

    @Test
    fun `formats call duration seconds accurately`() {
        assertEquals("00:42", TimeFormatters.formatCallSeconds(42L))
        assertEquals("12:03", TimeFormatters.formatCallSeconds(723L))
    }
}
