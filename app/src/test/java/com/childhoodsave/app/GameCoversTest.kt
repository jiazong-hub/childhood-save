package com.childhoodsave.app

import org.junit.Assert.assertEquals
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
}
