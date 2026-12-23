package com.childhoodsave.app

/** Shared breakpoints for launcher chrome and readable content width. */
internal const val LAUNCHER_RAIL_BREAKPOINT_DP = 600
internal const val LAUNCHER_RAIL_WIDTH_DP = 88
private const val LAUNCHER_RAIL_DIVIDER_DP = 1
internal const val LAUNCHER_MAX_CONTENT_WIDTH_DP = 960f
internal const val LAUNCHER_PAGE_MARGIN_DP = 20f

/** Detail-page icon actions keep the footprint of the former text buttons. */
internal const val DETAIL_ACTION_HEIGHT_DP = 48f
internal const val DETAIL_UNINSTALL_ACTION_WIDTH_DP = 66f
internal const val DETAIL_ACTION_GAP_DP = 10f

/** A revealed uninstall action uses the same 48dp column as the row's compact play button. */
internal const val INSTALLED_ROW_REVEAL_WIDTH_DP = 48f

/** Chrome is decided by the device's smallest width, not by a rotated window width. */
internal fun launcherUsesRail(smallestScreenWidthDp: Int): Boolean =
    smallestScreenWidthDp >= LAUNCHER_RAIL_BREAKPOINT_DP

/** Page padding that centers the normal list column without shrinking it on phones. */
internal fun launcherPageSidePaddingDp(windowWidthDp: Int, usesRail: Boolean = launcherUsesRail(windowWidthDp)): Float {
    val chrome = if (usesRail) LAUNCHER_RAIL_WIDTH_DP + LAUNCHER_RAIL_DIVIDER_DP else 0
    val available = (windowWidthDp - chrome).coerceAtLeast(0)
    return maxOf(LAUNCHER_PAGE_MARGIN_DP, (available - LAUNCHER_MAX_CONTENT_WIDTH_DP) / 2f)
}
