package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SaveBackupTest {
    @Test
    fun decodesFlashStorage() {
        val archive = """{"schema":1,"games":{"flash-game":{"slot":"saved"}}}"""
        assertEquals(mapOf("flash-game" to """{"slot":"saved"}"""), SaveBackup.parse(archive.byteInputStream()))
    }

    @Test
    fun rejectsBadVersionUnsafeGameIdAndNonStringStorage() {
        val invalid = listOf(
            """{"schema":2,"games":{"flash-game":{"slot":"saved"}}}""",
            """{"schema":1,"games":{"../outside":{"slot":"saved"}}}""",
            """{"schema":1,"games":{"flash-game":{"slot":123}}}"""
        )
        for (archive in invalid) {
            assertThrows(IllegalArgumentException::class.java) {
                SaveBackup.parse(archive.byteInputStream())
            }
        }
    }
}
