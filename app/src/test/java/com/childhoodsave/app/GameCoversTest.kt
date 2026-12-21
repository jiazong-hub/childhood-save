package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameCoversTest {
    @Test
    fun originalPcScreenshotIsDecodedAtFullResolution() {
        // 用户原版截图772×680；旧上限768会错误地选择sample=2，只剩386×340。
        assertEquals(1, GameCovers.sampleSizeFor(772))
        assertEquals(1, GameCovers.sampleSizeFor(768))
        assertEquals(1, GameCovers.sampleSizeFor(1600))
    }

    @Test
    fun onlyOversizedCoversAreDownsampledByPowersOfTwo() {
        assertEquals(2, GameCovers.sampleSizeFor(1601))
        assertEquals(2, GameCovers.sampleSizeFor(3200))
        assertEquals(4, GameCovers.sampleSizeFor(3202))
    }

    @Test
    fun wideDetailCoversUseFullAvailableWidthAtTheirOwnAspectRatio() {
        val gold = detailCoverDisplaySize(1080, 550, 400, 800)
        assertEquals(CoverDisplaySize(1080, 785), gold)
        val mines = detailCoverDisplaySize(1080, 1440, 949, 800)
        assertEquals(CoverDisplaySize(1080, 712), mines)
        val snow = detailCoverDisplaySize(1080, 1184, 533, 800)
        assertEquals(CoverDisplaySize(1080, 486), snow)
    }

    @Test
    fun beijingCoverShrinksTheContainerWidthInsteadOfLetterboxingInsideTheCard() {
        // Original 772x680 cover (aspect 1.1353), not distorted or cropped.
        val beijing = detailCoverDisplaySize(1080, 772, 680, 800)
        assertEquals(CoverDisplaySize(908, 800), beijing)
        assertTrue(beijing.width < 1080)
        assertTrue(kotlin.math.abs(beijing.width.toDouble() / beijing.height - 772.0 / 680.0) < 0.001)
        // The previous fixed-width 1080x800 FIT_CENTER would leave ~86px blank on each side.
        assertTrue(1080 - beijing.width > 0)
    }

    @Test
    fun anyAspectRatioRemainsWithinAvailableWidthAndMaxHeight() {
        val sizes = listOf(772 to 680, 1000 to 100, 300 to 1000, 16 to 9, 9 to 16)
        for ((w, h) in sizes) {
            val size = detailCoverDisplaySize(720, w, h, 640)
            assertTrue(size.width in 1..720)
            assertTrue(size.height in 1..640)
            assertTrue(kotlin.math.abs(size.width.toDouble() / size.height - w.toDouble() / h) < 0.01)
        }
        assertEquals(CoverDisplaySize(0, 0), detailCoverDisplaySize(0, 772, 680, 800))
        assertEquals(CoverDisplaySize(0, 0), detailCoverDisplaySize(1080, 0, 680, 800))
    }
}
