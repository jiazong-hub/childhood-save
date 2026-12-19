package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class CatalogTest {
    private val entry = """
        {
          "id": "snowcraft",
          "title": "SnowCraft",
          "versionCode": 10000,
          "builtin": true,
          "download": {
            "url": "https://github.com/example/games/releases/download/v1/example.csgame",
            "bytes": 100,
            "sha256": "${"a".repeat(64)}",
            "minLauncherVersionCode": 2
          }
        }
    """.trimIndent()

    @Test
    fun onlineEntryUsesValidatedDownloadAndCannotBecomeBuiltin() {
        val game = Catalog.parse(directory(entry), online = true).single()
        assertFalse(game.builtin)
        assertEquals(10000, game.download?.versionCode)
        assertEquals(2, game.download?.minLauncherVersionCode)
    }

    @Test
    fun rejectsDuplicateIdsAndInvalidDownloadMetadata() {
        assertThrows(IllegalArgumentException::class.java) {
            Catalog.parse(directory("$entry,$entry"), online = true)
        }
        for (invalid in listOf(
            entry.replace("https://", "http://"),
            entry.replace("${"a".repeat(64)}", "invalid"),
            entry.replace("\"bytes\": 100", "\"bytes\": 0")
        )) {
            assertThrows(IllegalArgumentException::class.java) {
                Catalog.parse(directory(invalid), online = true)
            }
        }
    }

    @Test
    fun directoryCoverIsOptionalAndBounded() {
        val hash = "b".repeat(64)
        val cover = ""","coverAsset":{"url":"https://example.com/cover.png","bytes":1200,"sha256":"$hash"}"""
        val withCover = entry.dropLast(1) + cover + "}"
        assertEquals(hash, Catalog.parse(directory(withCover), online = true).single().directoryCover?.sha256)
        assertThrows(IllegalArgumentException::class.java) {
            Catalog.parse(directory(withCover.replace("1200", "2097153")), online = true)
        }
    }

    private fun directory(entries: String) = """{"schema":1,"games":[$entries]}"""
}
