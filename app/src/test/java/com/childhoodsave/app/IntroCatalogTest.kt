package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IntroCatalogTest {

    @Test
    fun catalogCarriesIntroAndHighlightsForDetailPage() {
        val json = """
            {"schema":1,"games":[{
              "id":"snowcraft","title":"SnowCraft","versionCode":10001,
              "intro":"第一段。\n第二段。",
              "highlights":["一拖一放，立刻开打", "3v3 雪地对战"]
            }]}
        """.trimIndent()
        val game = Catalog.parse(json).single()
        assertEquals("第一段。\n第二段。", game.intro)
        assertEquals(listOf("一拖一放，立刻开打", "3v3 雪地对战"), game.highlights)
    }

    @Test
    fun highlightsAreTrimmedDroppedWhenBlankAndCappedAtSix() {
        val values = (1..8).joinToString(",") { "\" 看点 $it \"" }
        val json = """{"schema":1,"games":[{"id":"demo","title":"示例","highlights":[$values,"  ",""]}]}"""
        val game = Catalog.parse(json).single()
        assertEquals(6, game.highlights.size)
        assertEquals("看点 1", game.highlights.first())
        assertTrue(game.highlights.all { it.isNotBlank() && it == it.trim() })
    }

    @Test
    fun oldEntriesWithoutIntroRetainEmptyFieldsForFallback() {
        val game = Catalog.parse("""{"schema":1,"games":[{"id":"old","title":"旧包","description":"一句话"}]}""").single()
        assertEquals("", game.intro)
        assertTrue(game.highlights.isEmpty())
        assertEquals("一句话", game.description)
    }
}
