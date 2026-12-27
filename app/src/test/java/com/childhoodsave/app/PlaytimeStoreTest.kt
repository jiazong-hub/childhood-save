package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaytimeStoreTest {
    @Test
    fun zeroAndNegativeAreEmpty() {
        assertEquals(PlaytimeParts(0, 0, 0), playtimeParts(0))
        assertEquals(PlaytimeParts(0, 0, 0), playtimeParts(-60_000))
    }

    @Test
    fun secondsAreTruncatedToCompletedMinutes() {
        assertEquals(PlaytimeParts(0, 0, 0), playtimeParts(59_999))
        assertEquals(PlaytimeParts(0, 0, 1), playtimeParts(60_000))
        assertEquals(PlaytimeParts(0, 0, 59), playtimeParts(3_599_999))
    }

    @Test
    fun hoursAndDaysRollOver() {
        assertEquals(PlaytimeParts(0, 1, 0), playtimeParts(3_600_000))
        assertEquals(PlaytimeParts(0, 1, 1), playtimeParts(3_660_000))
        assertEquals(PlaytimeParts(1, 0, 0), playtimeParts(86_400_000))
        assertEquals(PlaytimeParts(1, 1, 1), playtimeParts(90_060_000))
        assertEquals(PlaytimeParts(12, 3, 45), playtimeParts(((12 * 1440) + (3 * 60) + 45) * 60_000L))
    }

    @Test
    fun displayFieldsAreZeroPaddedToTwoDigits() {
        assertEquals(PaddedPlaytime("00", "00", "00"), paddedPlaytime(0))
        assertEquals(PaddedPlaytime("00", "00", "01"), paddedPlaytime(60_000))
        assertEquals(PaddedPlaytime("05", "07", "09"), paddedPlaytime((((5 * 24) + 7) * 60 + 9) * 60_000L))
        assertEquals(PaddedPlaytime("12", "03", "45"), paddedPlaytime(((12 * 1440) + (3 * 60) + 45) * 60_000L))
    }

    @Test
    fun daysBeyondTwoDigitsAreNotTruncated() {
        assertEquals(PaddedPlaytime("123", "00", "00"), paddedPlaytime(123L * 24 * 60 * 60_000))
    }
}
