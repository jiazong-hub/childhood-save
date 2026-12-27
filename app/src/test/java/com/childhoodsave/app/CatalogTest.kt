package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CatalogTest {
    private val entry = """
        {
          "id": "snowcraft",
          "title": "SnowCraft",
          "versionCode": 10000,
          "download": {
            "url": "https://github.com/example/games/releases/download/v1/example.csgame",
            "bytes": 100,
            "sha256": "${"a".repeat(64)}",
            "minLauncherVersionCode": 2
          }
        }
    """.trimIndent()

    @Test
    fun onlineEntryUsesValidatedDownload() {
        val game = Catalog.parse(directory(entry), online = true).single()
        assertEquals(10000, game.download?.versionCode)
        assertEquals(2, game.download?.minLauncherVersionCode)
    }

    @Test
    fun baseCreditIsOptionalAndDefaultsToEmpty() {
        val oldGame = Catalog.parse(directory(entry), online = true).single()
        assertEquals("", oldGame.base)

        val credited = entry.dropLast(1) + ""","base":"arkits/road-rash"}"""
        val game = Catalog.parse(directory(credited), online = true).single()
        assertEquals("arkits/road-rash", game.base)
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

    @Test
    fun mirrorsAreParsedForDownloadAndDirectoryCover() {
        val giteeDownload = "https://gitee.com/example/mirror/raw/master/files/example.csgame"
        val giteeCover = "https://gitee.com/example/mirror/raw/master/files/cover.png"
        val withMirrors = """
            {
              "id": "snowcraft",
              "title": "SnowCraft",
              "versionCode": 10000,
              "download": {
                "url": "https://github.com/example/games/releases/download/v1/example.csgame",
                "bytes": 100,
                "sha256": "${"a".repeat(64)}",
                "minLauncherVersionCode": 2,
                "mirrors": {"gitee": "$giteeDownload"}
              },
              "coverAsset": {
                "url": "https://example.com/cover.png",
                "bytes": 1200,
                "sha256": "${"b".repeat(64)}",
                "mirrors": {"gitee": "$giteeCover"}
              }
            }
        """.trimIndent()
        val game = Catalog.parse(directory(withMirrors), online = true).single()
        assertEquals(giteeDownload, game.download?.mirrors?.get("gitee"))
        assertEquals(giteeCover, game.directoryCover?.mirrors?.get("gitee"))
    }

    @Test
    fun rejectsInsecureMirrorAddress() {
        val withMirror = entry.replace(
            """"minLauncherVersionCode": 2""",
            """"minLauncherVersionCode": 2, "mirrors": {"gitee": "http://gitee.com/example/mirror/raw/master/files/example.csgame"}"""
        )
        assertThrows(IllegalArgumentException::class.java) {
            Catalog.parse(directory(withMirror), online = true)
        }
    }

    @Test
    fun unlistedLocalImportStaysInMyGamesButNotInLibrary() {
        val listed = Catalog.parse(directory(entry)).single().copy(platform = "PC")
        val localOnly = listed.copy(
            id = "local-only-test-game",
            title = "本地导入",
            platform = "Local",
            download = null,
            catalogListed = false,
        )
        val merged = listOf(listed, localOnly)
        // 统一列表仍供“我的游戏”按已安装状态使用。
        assertEquals(setOf("snowcraft", "local-only-test-game"), merged.map { it.id }.toSet())
        // 游戏库只看得到目录成员，平台筛选的来源也不应带上未知本地包。
        assertEquals(listOf("snowcraft"), Catalog.libraryGames(merged).map { it.id })
        assertEquals(listOf("PC"), Catalog.libraryGames(merged).map { it.platform }.distinct())
    }

    @Test
    fun installedGameThatIsAlsoListedStillAppearsInLibrary() {
        val installedListed = Catalog.parse(directory(entry)).single()
        assertEquals(true, installedListed.catalogListed)
        assertEquals(listOf("snowcraft"), Catalog.libraryGames(listOf(installedListed)).map { it.id })
    }

    private fun directory(entries: String) = """{"schema":1,"games":[$entries]}"""
}
