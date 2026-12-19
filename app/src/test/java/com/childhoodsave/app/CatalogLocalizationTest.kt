package com.childhoodsave.app

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogLocalizationTest {

    @After
    fun resetLanguage() {
        LanguageManager.current = AppLanguage.ZH
    }

    private val localized = """
        {"schema":1,"games":[{
          "id":"sample","title":"中文标题","subtitle":"中文副标题","description":"中文简介",
          "intro":"中文长介绍","controls":"中文操作","highlights":["中文看点一","中文看点二"],
          "locales":{"en":{
            "title":"English title","subtitle":"English subtitle","description":"English description",
            "intro":"English intro","controls":"English controls",
            "highlights":["English highlight one","English highlight two"]
          }}
        }]}
    """.trimIndent()

    @Test
    fun catalogUsesEnglishLocalesWhenEnglishIsSelected() {
        val game = Catalog.parse(localized, language = AppLanguage.EN).single()
        assertEquals("English title", game.title)
        assertEquals("English subtitle", game.subtitle)
        assertEquals("English description", game.description)
        assertEquals("English intro", game.intro)
        assertEquals("English controls", game.controls)
        assertEquals(listOf("English highlight one", "English highlight two"), game.highlights)
    }

    @Test
    fun chineseKeepsLegacyBaseFields() {
        val game = Catalog.parse(localized, language = AppLanguage.ZH).single()
        assertEquals("中文标题", game.title)
        assertEquals("中文副标题", game.subtitle)
        assertEquals("中文简介", game.description)
        assertEquals("中文长介绍", game.intro)
        assertEquals("中文操作", game.controls)
        assertEquals(listOf("中文看点一", "中文看点二"), game.highlights)
    }

    @Test
    fun missingEnglishFieldsFallBackToLegacyChinese() {
        val json = """
            {"schema":1,"games":[{
              "id":"legacy","title":{"zh-CN":"旧标题","en":"Legacy title"},"subtitle":"旧副标题",
              "description":"旧简介","intro":"旧介绍","controls":"旧操作","highlights":["旧看点"],
              "locales":{"en":{"subtitle":"Only this was translated"}}
            }]}
        """.trimIndent()
        val game = Catalog.parse(json, language = AppLanguage.EN).single()
        assertEquals("Legacy title", game.title)
        assertEquals("Only this was translated", game.subtitle)
        assertEquals("旧简介", game.description)
        assertEquals("旧介绍", game.intro)
        assertEquals("旧操作", game.controls)
        assertEquals(listOf("旧看点"), game.highlights)
    }

    @Test
    fun englishTitleObjectIsUsedWithoutLocales() {
        val json = """
            {"schema":1,"games":[{
              "id":"named","title":{"zh-CN":"中文名","en":"English Name"}
            }]}
        """.trimIndent()
        assertEquals("English Name", Catalog.parse(json, language = AppLanguage.EN).single().title)
        assertEquals("中文名", Catalog.parse(json, language = AppLanguage.ZH).single().title)
    }

    @Test
    fun englishEmptyHighlightsFallBackToLegacyHighlights() {
        val json = """
            {"schema":1,"games":[{
              "id":"highlights","title":"T","highlights":["旧看点"],
              "locales":{"en":{"highlights":[]}}
            }]}
        """.trimIndent()
        val game = Catalog.parse(json, language = AppLanguage.EN).single()
        assertTrue(game.highlights == listOf("旧看点"))
    }
}
