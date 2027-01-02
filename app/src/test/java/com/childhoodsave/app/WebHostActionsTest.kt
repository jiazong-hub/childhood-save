package com.childhoodsave.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebHostActionsTest {

    private val host = "beach-head-2002.childhood.invalid"
    private val origin = "https://$host"
    private val request =
        """{"protocol":"host-actions-v1","action":"exit-to-launcher"}"""

    @Test
    fun acceptsVersionedExitRequestFromMainFrameAtExpectedOrigin() {
        assertTrue(WebHostActions.isExitRequest(request, true, origin, host))
        assertTrue(WebHostActions.isExitRequest(request, true, "$origin/", host))
    }

    @Test
    fun rejectsNonMainFrameAndForeignOrigins() {
        assertFalse(WebHostActions.isExitRequest(request, false, origin, host))
        assertFalse(WebHostActions.isExitRequest(request, true, null, host))
        assertFalse(WebHostActions.isExitRequest(request, true, "http://$host", host))
        assertFalse(WebHostActions.isExitRequest(request, true, "https://other.childhood.invalid", host))
        assertFalse(WebHostActions.isExitRequest(request, true, "https://$host:8443", host))
        assertFalse(WebHostActions.isExitRequest(request, true, "https://$host/path", host))
    }

    @Test
    fun rejectsMalformedAndUnsupportedRequests() {
        assertFalse(WebHostActions.isExitRequest(null, true, origin, host))
        assertFalse(WebHostActions.isExitRequest("", true, origin, host))
        assertFalse(WebHostActions.isExitRequest("exit-to-launcher", true, origin, host))
        assertFalse(WebHostActions.isExitRequest("[]", true, origin, host))
        assertFalse(WebHostActions.isExitRequest("""{"protocol":"host-actions-v2","action":"exit-to-launcher"}""", true, origin, host))
        assertFalse(WebHostActions.isExitRequest("""{"protocol":"host-actions-v1","action":"restart"}""", true, origin, host))
        assertFalse(WebHostActions.isExitRequest("$request trailing", true, origin, host))
        assertFalse(WebHostActions.isExitRequest(" ".repeat(WebHostActions.MAX_MESSAGE_LENGTH) + request, true, origin, host))
    }
}
