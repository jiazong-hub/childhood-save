package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherLayoutTest {
    @Test
    fun phonesUseBottomNavigationAndKeepTheirMargins() {
        for (width in listOf(320, 360, 411, 599)) {
            assertFalse("$width dp", launcherUsesRail(width))
            assertEquals(20f, launcherPageSidePaddingDp(width), 0.001f)
        }
    }

    @Test
    fun tabletsUseRailAndReadableCenteredColumn() {
        for (width in listOf(600, 640, 720, 800, 914, 1280, 1600)) assertTrue("$width dp", launcherUsesRail(width))
        // Very wide windows stay at 960 dp, leaving symmetric but smaller side margins.
        assertEquals((1280 - 89 - 960) / 2f, launcherPageSidePaddingDp(1280), 0.001f)
        assertEquals(960f, 1280 - 89 - 2 * launcherPageSidePaddingDp(1280), 0.001f)
        // A narrow tablet just above the rail breakpoint keeps the 20 dp minimum page margin.
        assertEquals(20f, launcherPageSidePaddingDp(720), 0.001f)
    }

    @Test
    fun detailIconActionsKeepTheirLargeFootprintAndSwipeAlignsWithPlayColumn() {
        // These are the pre-icon text-button dimensions, not the compact 40/48dp icon size.
        assertEquals(48f, DETAIL_ACTION_HEIGHT_DP, 0.001f)
        assertEquals(66f, DETAIL_UNINSTALL_ACTION_WIDTH_DP, 0.001f)
        assertEquals(10f, DETAIL_ACTION_GAP_DP, 0.001f)
        // Revealing only the icon button puts it in the same right-hand column as Play.
        assertEquals(48f, INSTALLED_ROW_REVEAL_WIDTH_DP, 0.001f)
        assertEquals(48, DETAIL_ACTION_HEIGHT_DP.toInt())
        assertTrue(DETAIL_UNINSTALL_ACTION_WIDTH_DP >= 48f)
    }

}
