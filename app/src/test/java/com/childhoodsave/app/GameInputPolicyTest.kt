package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameInputPolicyTest {
    @Test
    fun rightEdgeExclusionIsOnlyForSnowCraftFlash() {
        assertTrue(needsSnowCraftRightEdgeExclusion("snowcraft", isFlash = true))
        assertFalse(needsSnowCraftRightEdgeExclusion("another-flash-game", isFlash = true))
        assertFalse(needsSnowCraftRightEdgeExclusion("snowcraft", isFlash = false))
    }

    @Test
    fun stageBoundsMatchShowAllInTheObservedLandscapeWebView() {
        val bounds = snowCraftStageBounds(2272, 1080)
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
        val bounds = snowCraftStageBounds(2272, 1080)
        val point = bounds.clamp(2257f, 500f)
        assertEquals(bounds.right - 12f * bounds.scale, point.x, 0.01f)
        assertEquals(500f, point.y, 0.01f)
        assertTrue(bounds.contains(point.x, point.y))
    }

    @Test
    fun portraitStageBoundsAlsoStayInsideTheView() {
        val bounds = snowCraftStageBounds(1080, 2400)
        assertEquals(0f, bounds.left, 0.1f)
        assertEquals(1080f, bounds.right, 0.1f)
        assertEquals(908.1f, bounds.top, 0.2f)
        assertEquals(1491.9f, bounds.bottom, 0.2f)
    }
}
