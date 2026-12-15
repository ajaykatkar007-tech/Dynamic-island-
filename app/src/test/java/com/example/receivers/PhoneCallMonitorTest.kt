package com.example.receivers

import com.example.domain.model.CallStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneCallMonitorTest {

    @Test
    fun `first active state resolves caller to incoming number or Active Call`() {
        val withNumber = resolveActiveCallIdentity(
            previousStatus = null,
            lastCallerName = "Active Call",
            lastNumber = "",
            incomingNumber = "+1-555-0100"
        )
        assertEquals("+1-555-0100", withNumber.first)
        assertEquals("+1-555-0100", withNumber.second)

        val withoutNumber = resolveActiveCallIdentity(
            previousStatus = null,
            lastCallerName = "Active Call",
            lastNumber = "",
            incomingNumber = null
        )
        assertEquals("Active Call", withoutNumber.first)
        assertEquals("", withoutNumber.second)
    }

    @Test
    fun `incoming call identity is retained when offhook has no new number`() {
        val identity = resolveActiveCallIdentity(
            previousStatus = CallStatus.INCOMING,
            lastCallerName = "Incoming Call",
            lastNumber = "",
            incomingNumber = null
        )

        assertEquals("Incoming Call", identity.first)
        assertEquals("", identity.second)
    }
}
