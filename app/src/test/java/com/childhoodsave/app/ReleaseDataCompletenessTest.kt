package com.childhoodsave.app

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Checks the real repository data, not a synthetic catalogue fixture.
 * A missing English field in a shipped game must fail the build before release.
 */
class ReleaseDataCompletenessTest {
    private val han = Regex("[\\u3400-\\u9fff]")

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")!!).absoluteFile
        while (true) {
            if (File(dir, "games-src").isDirectory && File(dir, "catalog.json").isFile) return dir
            dir = dir.parentFile ?: error("cannot locate repository root")
        }
    }

    private fun gameArray(games: List<GameInfo>): Map<String, GameInfo> = games.associateBy { it.id }

    private fun assertEnglish(game: GameInfo, context: String) {
        val required = mapOf(
            "title" to game.title,
            "subtitle" to game.subtitle,
            "description" to game.description,
            "intro" to game.intro,
            "controls" to game.controls,
        )
        for ((field, value) in required) {
            assertTrue("$context: English $field is blank", value.isNotBlank())
            assertFalse("$context: English $field contains Han characters: $value", han.containsMatchIn(value))
        }
        assertTrue("$context: English highlights are missing", game.highlights.isNotEmpty())
        for (line in game.highlights) {
            assertTrue("$context: English highlight is blank", line.isNotBlank())
            assertFalse("$context: English highlight contains Han characters: $line", han.containsMatchIn(line))
        }
    }

    @Test
    fun shippedCatalogHasCompleteChineseEnglishAndChangelogs() {
        val root = repoRoot()
        val text = File(root, "catalog.json").readText(Charsets.UTF_8)
        val raw = JSONObject(text).getJSONArray("games")
        assertTrue("catalog should contain shipped game entries", raw.length() >= 2)
        for (i in 0 until raw.length()) {
            val item = raw.getJSONObject(i)
            val id = item.getString("id")
            val english = item.optJSONObject("locales")?.optJSONObject("en")
                ?: error("$id: catalog has no locales.en")
            for (key in listOf("title", "subtitle", "description", "intro", "controls")) {
                assertTrue("$id: catalog locales.en.$key is missing", english.optString(key).isNotBlank())
            }
            val enHighlights = english.optJSONArray("highlights")
            assertTrue("$id: catalog locales.en.highlights is missing", enHighlights != null && enHighlights.length() > 0)
            val changes = item.getJSONArray("changelog")
            assertTrue("$id: catalog changelog is empty", changes.length() > 0)
            for (j in 0 until changes.length()) {
                val entry = changes.getJSONObject(j).getJSONObject("changes")
                for (lang in listOf("zh", "en")) {
                    val lines = entry.getJSONArray(lang)
                    assertTrue("$id ${changes.getJSONObject(j).getString("version")}: changelog.$lang is empty", lines.length() > 0)
                    for (k in 0 until lines.length()) assertTrue("$id: blank changelog.$lang line", lines.getString(k).isNotBlank())
                }
            }
        }
        for (game in gameArray(Catalog.parse(text, online = true, language = AppLanguage.EN)).values) assertEnglish(game, "catalog/${game.id}")
    }

    @Test
    fun currentGameSourcesMatchShippedCatalogInBothLanguages() {
        val root = repoRoot()
        val catalogText = File(root, "catalog.json").readText(Charsets.UTF_8)
        val rootObject = JSONObject(catalogText).getJSONArray("games")
        val catalogIds = (0 until rootObject.length()).map { rootObject.getJSONObject(it).getString("id") }.toSet()
        val sources = File(root, "games-src").listFiles().orEmpty().filter { it.isDirectory }.mapNotNull { dir ->
            val manifest = File(dir, "manifest.json").takeIf { it.isFile } ?: return@mapNotNull null
            val objectValue = JSONObject(manifest.readText(Charsets.UTF_8))
            val id = objectValue.getString("gameId")
            if (id !in catalogIds) return@mapNotNull null
            id to manifest
        }.toMap()
        assertTrue("Beijing source manifest must be active", "beijing-fushengji" in sources)
        for ((id, manifest) in sources) {
            val sourceObject = JSONObject(manifest.readText(Charsets.UTF_8)).put("id", id)
            val wrapped = """{"schema":1,"games":[$sourceObject]}"""
            val zh = Catalog.parse(wrapped, language = AppLanguage.ZH).single()
            val en = Catalog.parse(wrapped, language = AppLanguage.EN).single()
            val catZh = gameArray(Catalog.parse(catalogText, language = AppLanguage.ZH))[id] ?: error("$id: missing from catalog")
            val catEn = gameArray(Catalog.parse(catalogText, language = AppLanguage.EN))[id] ?: error("$id: missing from catalog")
            assertEnglish(en, "manifest/$id")
            for (field in listOf("id", "version", "versionCode", "platform", "year", "subtitle", "description", "intro", "controls", "highlights", "base")) {
                assertEquals("$id: catalog zh $field drifted from manifest", valueOf(zh, field), valueOf(catZh, field))
                assertEquals("$id: catalog en $field drifted from manifest", valueOf(en, field), valueOf(catEn, field))
            }
            assertEquals("$id: catalog zh title drifted", zh.title, catZh.title)
            assertEquals("$id: catalog en title drifted", en.title, catEn.title)
        }
    }

    @Test
    fun catalogBaseCreditsAreEmptyOrValidGithubSlugs() {
        val root = repoRoot()
        val catalog = Catalog.parse(
            File(root, "catalog.json").readText(Charsets.UTF_8),
            online = true
        )
        for (game in catalog) {
            assertTrue(
                "${game.id}: invalid base credit ${game.base}",
                game.base.isEmpty() || BaseCredit.isValid(game.base)
            )
        }
    }

    @Test
    fun launcherHasNoBundledGameCatalogOrGameSpecificControlCopy() {
        val root = repoRoot()
        assertFalse("launcher must not bundle game catalog", File(root, "app/src/main/assets/catalog.json").exists())
        val legal = File(root, "app/src/main/assets/legal/THIRD_PARTY.md").readText(Charsets.UTF_8)
        assertFalse("in-app software notice must not contain per-game content", legal.contains("SnowCraft") || legal.contains("北京浮生记") || legal.contains("打雪仗"))
        val english = File(root, "app/src/main/java/com/childhoodsave/app/EnText.kt").readText(Charsets.UTF_8)
        assertFalse("launcher must not hardcode SnowCraft player instructions", english.contains("打雪仗") || english.contains("SnowCraft"))
    }

    @Test
    fun thirdPartyNoticesTrackTheActuallyBundledDirectVersions() {
        val root = repoRoot()
        val asset = File(root, "app/src/main/assets/legal/THIRD_PARTY.md").readText(Charsets.UTF_8)
        val rootDoc = File(root, "THIRD_PARTY.md").readText(Charsets.UTF_8)
        val webkit = Regex("""androidx\.webkit:webkit:([0-9.]+)""")
            .find(File(root, "app/build.gradle").readText(Charsets.UTF_8))?.groupValues?.get(1)
            ?: error("cannot read AndroidX WebKit version")
        val ruffle = Regex("""0\.9\.0-nightly\.\d{4}\.\d+\.\d+""")
            .find(File(root, "app/src/main/assets/ruffle/ruffle.js").readText(Charsets.UTF_8))?.value
            ?: error("cannot read bundled Ruffle version")
        for ((name, text) in listOf("in-app" to asset, "root" to rootDoc)) {
            assertTrue("$name notice does not mention bundled AndroidX WebKit $webkit", text.contains("AndroidX WebKit `$webkit`"))
            assertTrue("$name notice does not mention bundled Ruffle $ruffle", text.contains(ruffle))
            assertTrue("$name notice must include Kotlin runtime", text.contains("Kotlin Standard Library"))
            assertTrue("$name notice must include JetBrains annotations", text.contains("JetBrains Annotations"))
        }
    }

    @Test
    fun embeddedRuntimeNoticesListTheShippedNativeDependenciesAndLicences() {
        val root = repoRoot()
        val notices = listOf(
            "in-app" to File(root, "app/src/main/assets/legal/THIRD_PARTY.md").readText(Charsets.UTF_8),
            "root" to File(root, "THIRD_PARTY.md").readText(Charsets.UTF_8)
        )
        for ((where, text) in notices) {
            for (component in listOf("SDL3", "libc++", "FreeType", "libjpeg-turbo", "stb", "Wingdings", "Bounce")) {
                assertTrue("$where notice does not mention $component", text.contains(component))
            }
        }
        val licences = File(
            root, "app/src/main/assets/legal/ROADRASH-RUNTIME-LICENSES.txt"
        ).readText(Charsets.UTF_8)
        for (marker in listOf(
            "SDL 3.4.8",
            "LLVM Project NOTICE",
            "The FreeType Project LICENSE",
            "Independent JPEG Group",
            "GNU LESSER GENERAL PUBLIC LICENSE",
            "Public Domain"
        )) {
            assertTrue("embedded runtime licence file is missing $marker", licences.contains(marker))
        }
    }

    @Test
    fun bounceRuntimeLicenceBundleCoversEngineRustAndCrates() {
        val root = repoRoot()
        val text = File(
            root, "app/src/main/assets/legal/BOUNCE-RUNTIME-LICENSES.txt"
        ).readText(Charsets.UTF_8)
        for (marker in listOf(
            "BOUNCE RE — MIT LICENSE",
            "Copyright (c) 2026 Zacharias Xenakis",
            "RUST STANDARD LIBRARY",
            "RUST CRATES LINKED INTO OR USED TO BUILD THE RUNTIME",
            "embedded-graphics-core 0.4.1",
            "SDL3 — ZLIB LICENSE",
            "Copyright (C) 1997-2026 Sam Lantinga"
        )) {
            assertTrue("Bounce runtime licence bundle is missing $marker", text.contains(marker))
        }
        val licenses = File(root, "app/src/main/assets/legal/THIRD_PARTY.md").readText(Charsets.UTF_8)
        assertTrue("in-app software notice must mention the Bounce RE runtime", licenses.contains("Bounce RE"))
        val rootDoc = File(root, "THIRD_PARTY.md").readText(Charsets.UTF_8)
        assertTrue("root software notice must mention the Bounce RE runtime", rootDoc.contains("Bounce RE"))
    }

    private fun valueOf(game: GameInfo, field: String): Any = when (field) {
        "id" -> game.id
        "version" -> game.version
        "versionCode" -> game.versionCode
        "platform" -> game.platform
        "year" -> game.year
        "subtitle" -> game.subtitle
        "description" -> game.description
        "intro" -> game.intro
        "controls" -> game.controls
        "highlights" -> game.highlights
        "base" -> game.base
        else -> error("unknown field $field")
    }
}
