package com.childhoodsave.app

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebGameLifecycleTest {

    private fun manifest(runtime: String): JSONObject = JSONObject("""{"runtime":$runtime}""")

    @Test
    fun hostPauseContractIsOptInForWebPackagesOnly() {
        assertTrue(
            supportsHostPause(
                manifest("""{"id":"web-js","entry":"game/index.html","lifecycle":"host-pause-v1"}""")
            )
        )
        assertTrue(
            supportsHostPause(
                manifest("""{"entry":"game/index.html","lifecycle":"host-pause-v1"}""")
            )
        )
        assertFalse(supportsHostPause(manifest("""{"id":"web-js","entry":"game/index.html"}""")))
        assertFalse(
            supportsHostPause(
                manifest("""{"id":"flash-ruffle","entry":"game/movie.swf","lifecycle":"host-pause-v1"}""")
            )
        )
        assertFalse(
            supportsHostPause(
                manifest("""{"id":"web-js","entry":"game/index.html","lifecycle":"another-contract"}""")
            )
        )
        assertFalse(supportsHostPause(null))
    }

    @Test
    fun suspensionCoversBackgroundOverlayAndFinish() {
        assertFalse(isGameSuspended(foreground = true, overlayPaused = false, finishing = false))
        assertTrue(isGameSuspended(foreground = false, overlayPaused = false, finishing = false))
        assertTrue(isGameSuspended(foreground = true, overlayPaused = true, finishing = false))
        assertTrue(isGameSuspended(foreground = true, overlayPaused = false, finishing = true))
        assertTrue(isGameSuspended(foreground = false, overlayPaused = true, finishing = true))
    }

    @Test
    fun pageMustSynchronouslyAcknowledgeTheRequestedState() {
        assertTrue(webHostPauseScript(true).contains("return f(true)===true"))
        assertTrue(webHostPauseScript(false).contains("return f(false)===true"))
        assertEquals("ok", webHostPauseResult("\"ok\""))
        assertTrue(webHostPauseAccepted("\"ok\""))
        assertFalse(webHostPauseAccepted("\"missing\""))
        assertFalse(webHostPauseAccepted("\"rejected\""))
        assertFalse(webHostPauseAccepted("\"error\""))
        assertFalse(webHostPauseAccepted("\"ok\" trailing"))
        assertFalse(webHostPauseAccepted(null))
        assertFalse(webHostPauseAccepted("true"))
    }
}
