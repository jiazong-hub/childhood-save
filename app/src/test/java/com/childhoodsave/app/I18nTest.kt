package com.childhoodsave.app

import org.json.JSONException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.net.SocketTimeoutException

class I18nTest {

    @After
    fun resetLanguage() {
        LanguageManager.current = AppLanguage.ZH
    }

    @Test
    fun threeLanguageModesResolveAsSpecified() {
        assertEquals(AppLanguage.ZH, LanguageManager.resolveLanguage(LanguageManager.CHINESE, "en-US"))
        assertEquals(AppLanguage.EN, LanguageManager.resolveLanguage(LanguageManager.ENGLISH, "zh-CN"))
        assertEquals(AppLanguage.ZH, LanguageManager.resolveLanguage(LanguageManager.SYSTEM, "zh-CN"))
        assertEquals(AppLanguage.ZH, LanguageManager.resolveLanguage(LanguageManager.SYSTEM, "zh-TW"))
        assertEquals(AppLanguage.EN, LanguageManager.resolveLanguage(LanguageManager.SYSTEM, "ja-JP"))
        assertEquals(AppLanguage.EN, LanguageManager.resolveLanguage("unexpected", "fr-FR"))
    }

    @Test
    fun publicTextHelpersUseEnglishWhenSelected() {
        LanguageManager.current = AppLanguage.EN
        assertEquals("Cancel", tr("取消"))
        assertEquals("Downloading 42%", trf("正在下载 {0}%", 42))
        assertEquals("Warm Ivory", themeDisplayName("warm"))
        assertEquals("Graphite", themeDisplayName("graphite"))
        assertEquals("Connection timed out. Check your network and try again", friendlyErrorMessage(SocketTimeoutException()))
        assertEquals("Invalid content format; it may be corrupted", friendlyErrorMessage(JSONException("bad")))
        val info = versionInfoText("1.0.0", 10000, "0.9.0", 796100, 800000)
        assertTrue(info.contains("Version 1.0.0 (versionCode 10000)"))
        assertTrue(info.contains("Installed version 0.9.0"))
        assertTrue(info.contains("Download size"))
        assertTrue(info.contains("Installed size"))
        assertEquals("Play", gameActionLabel(installed = true, hasDownload = true))
    }

    @Test
    fun englishDictionaryCoversEveryStaticAndFormattedTrKey() {
        val dir = locateSourceDir()
        val regex = Regex("(?<![\\w.])trf?\\(\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
        val keys = LinkedHashSet<String>()
        dir.listFiles { file -> file.isFile && file.extension == "kt" }!!.forEach { file ->
            regex.findAll(file.readText(Charsets.UTF_8)).forEach { match ->
                keys.add(
                    match.groupValues[1]
                        .replace("\\n", "\n")
                        .replace("\\\"", "\"")
                        .replace("\\\\", "\\")
                )
            }
        }
        assertTrue("source key scan unexpectedly empty", keys.size > 200)
        val missing = keys - EnText.map.keys
        assertTrue("missing English keys: $missing", missing.isEmpty())
        // These keys are passed through tr(when(...)) instead of a direct tr("literal") call.
        assertTrue(
            EnText.map.keys.containsAll(
                listOf("暖米白", "鼠尾草绿", "雾霾蓝", "藕荷", "石墨")
            )
        )
    }

    private fun locateSourceDir(): File {
        var dir = File(System.getProperty("user.dir")!!).absoluteFile
        while (true) {
            for (candidate in listOf(
                File(dir, "src/main/java/com/childhoodsave/app"),
                File(dir, "app/src/main/java/com/childhoodsave/app")
            )) {
                if (candidate.isDirectory) return candidate
            }
            dir = dir.parentFile ?: error("cannot locate app source directory")
        }
    }
}
