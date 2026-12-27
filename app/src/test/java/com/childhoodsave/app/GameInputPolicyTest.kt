package com.childhoodsave.app

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameInputPolicyTest {
    private fun manifest(extra: String = ""): JSONObject = JSONObject(
        """{"hostInput":{"schemaVersion":1,
        "stagePointerClamp":{"width":592,"height":320,"fit":"contain","rightInset":12,"bottomInset":1,"cancelAsUp":true},
        "rightEdgeGestureExclusion":{"widthDp":200,"minApi":29}$extra}}"""
    )

    @Test
    fun noHostInputMeansNoGameSpecificBehaviour() {
        assertNull(HostInputPolicy.parse(null))
        assertNull(HostInputPolicy.parse(JSONObject("{}")))
    }

    @Test
    fun policyComesFromManifestNotGameId() {
        val policy = HostInputPolicy.parse(manifest())
        assertNotNull(policy)
        assertEquals(592f, policy!!.stagePointerClamp!!.width, 0f)
        assertEquals(320f, policy.stagePointerClamp!!.height, 0f)
        assertEquals(12f, policy.stagePointerClamp!!.rightInset, 0f)
        assertTrue(policy.stagePointerClamp!!.cancelAsUp)
        assertEquals(200f, policy.rightEdgeGestureExclusion!!.widthDp, 0f)
        assertEquals(29, policy.rightEdgeGestureExclusion!!.minApi)
    }

    @Test
    fun stageBoundsMatchShowAllInTheObservedLandscapeWebView() {
        val clamp = HostInputPolicy.parse(manifest())!!.stagePointerClamp!!
        val bounds = clamp.bounds(2272, 1080)
        assertEquals(137f, bounds.left, 0.1f)
        assertEquals(2135f, bounds.right, 0.1f)
        assertEquals(0f, bounds.top, 0.1f)
        assertEquals(1080f, bounds.bottom, 0.1f)
        assertTrue(bounds.contains(137f, 0f))
        assertFalse(bounds.contains(136f, 10f))
        assertFalse(bounds.contains(2257f, 500f))
    }

    @Test
    fun rightLetterboxPointerIsClampedToTheStage() {
        val clamp = HostInputPolicy.parse(manifest())!!.stagePointerClamp!!
        val bounds = clamp.bounds(2272, 1080)
        val point = bounds.clamp(2257f, 500f, clamp.rightInset, clamp.bottomInset)
        assertEquals(bounds.right - 12f * bounds.scale, point.x, 0.01f)
        assertEquals(500f, point.y, 0.01f)
        assertTrue(bounds.contains(point.x, point.y))
    }

    @Test
    fun portraitStageBoundsAlsoStayInsideTheView() {
        val clamp = HostInputPolicy.parse(manifest())!!.stagePointerClamp!!
        val bounds = clamp.bounds(1080, 2400)
        assertEquals(0f, bounds.left, 0.1f)
        assertEquals(1080f, bounds.right, 0.1f)
        assertEquals(908.1f, bounds.top, 0.2f)
        assertEquals(1491.9f, bounds.bottom, 0.2f)
    }

    @Test
    fun invalidHostInputIsIgnoredInsteadOfCrashing() {
        assertNull(HostInputPolicy.parse(JSONObject("""{"hostInput":{"schemaVersion":1,"stagePointerClamp":{"width":0,"height":320}}}""")))
        val badFit = manifest().also {
            it.getJSONObject("hostInput").getJSONObject("stagePointerClamp").put("fit", "cover")
        }
        val badFitPolicy = HostInputPolicy.parse(badFit)
        assertNotNull(badFitPolicy)
        assertNull(badFitPolicy!!.stagePointerClamp)
        assertNotNull(badFitPolicy.rightEdgeGestureExclusion)
        val tooWide = manifest().also {
            it.getJSONObject("hostInput").getJSONObject("rightEdgeGestureExclusion").put("widthDp", 201)
        }
        val tooWidePolicy = HostInputPolicy.parse(tooWide)
        assertNotNull(tooWidePolicy)
        assertNull(tooWidePolicy!!.rightEdgeGestureExclusion)
        assertNotNull(tooWidePolicy.stagePointerClamp)
    }
}
