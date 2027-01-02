package com.childhoodsave.app

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ChangelogTest {
    @After
    fun resetLanguage() {
        LanguageManager.current = AppLanguage.ZH
    }

    private val fixture = """
        {"changelog":[
          {"versionCode":3,"version":"1.0.3","changes":{"zh":["新增日志"],"en":["Added release notes"]}},
          {"versionCode":2,"version":"1.0.2","changes":{"zh":["新增英文资料"]}},
          {"versionCode":1,"version":"1.0.1","changes":{"zh":["新增简介"],"en":["Added intro"]}},
          {"versionCode":3,"version":"duplicate","changes":{"zh":["忽略重复"]}},
          {"versionCode":0,"version":"bad","changes":{"zh":["忽略非法"]}},
          {"versionCode":4,"version":"no changes","changes":{}}
        ]}
    """.trimIndent()

    @Test
    fun parsesNewestFirstDropsInvalidAndDuplicateEntries() {
        val entries = Changelog.parseRoot(fixture)
        assertEquals(listOf(3, 2, 1), entries.map { it.versionCode })
        assertEquals("1.0.3", entries.first().version)
        assertEquals(listOf("Added release notes"), entries.first().lines(AppLanguage.EN))
    }

    @Test
    fun languageFallbackAndFormattingWork() {
        val entries = Changelog.parseRoot(fixture)
        val onlyChinese = entries.first { it.versionCode == 2 }
        assertEquals(listOf("新增英文资料"), onlyChinese.lines(AppLanguage.EN))
        val onlyEnglish = Changelog.parseRoot(
            """{"changelog":[{"versionCode":1,"version":"1","changes":{"en":["Only English"]}}]}"""
        ).single()
        assertEquals(listOf("Only English"), onlyEnglish.lines(AppLanguage.ZH))
        LanguageManager.current = AppLanguage.EN
        assertEquals("v1.0.3\n• Added release notes", Changelog.format(listOf(entries.first())))
    }

    @Test
    fun rangeAndLatestUseVersionCodes() {
        val entries = Changelog.parseRoot(fixture)
        assertEquals(listOf(3, 2), Changelog.between(entries, 1, 3).map { it.versionCode })
        assertEquals(2, Changelog.latestUpTo(entries, 2)?.versionCode)
        assertEquals(3, Changelog.latestUpTo(entries, 99)?.versionCode)
        assertEquals(null, Changelog.latestUpTo(entries, 0))
    }

    @Test
    fun mergePrefersInstalledHistoryAndAddsNewerCatalogEntries() {
        val installed = Changelog.parseRoot(
            """{"changelog":[{"versionCode":2,"version":"1.0.2","changes":{"zh":["已安装包里的记录"]}}]}"""
        )
        val fromCatalog = Changelog.parseRoot(
            """{"changelog":[
              {"versionCode":3,"version":"1.0.3","changes":{"zh":["目录里的新版本"]}},
              {"versionCode":2,"version":"1.0.2-catalog","changes":{"zh":["目录里的旧版副本"]}}
            ]}"""
        )
        val merged = Changelog.merge(installed, fromCatalog)
        assertEquals(listOf(3, 2), merged.map { it.versionCode })
        assertEquals("1.0.3", merged.first().version)
        assertEquals(listOf("已安装包里的记录"), merged.last().lines(AppLanguage.ZH))
        assertEquals(2, Changelog.merge(emptyList(), fromCatalog).size)
    }

    @Test
    fun launcherAndCatalogParsersCarryTheirOwnLogs() {
        val release = UpdateClient.parse(
            """{"launcher":{"versionCode":2,"versionName":"1.0",
               "releaseUrl":"https://github.com/example/launcher/releases/tag/v1",
               "changelog":[{"versionCode":2,"version":"1.0","changes":{"zh":["启动器更新"],"en":["Launcher update"]}}]}}"""
        )
        assertEquals(listOf("Launcher update"), release.changelog.single().lines(AppLanguage.EN))

        val game = Catalog.parse(
            """{"schema":1,"games":[{"id":"sample","title":"Sample","versionCode":10003,
               "changelog":[{"versionCode":10003,"version":"1.0.3","changes":{"zh":["数据包更新"],"en":["Data package update"]}}]}]}""",
            language = AppLanguage.EN
        ).single()
        assertEquals(10003, game.changelog.single().versionCode)
        assertEquals(listOf("Data package update"), game.changelog.single().lines(AppLanguage.EN))
    }

    @Test
    fun bundledLauncherSnapshotIsValidAndIncludesTheCandidateVersion() {
        val file = locateAsset("launcher-changelog.json")
        val entries = Changelog.parseRoot(file.readText(Charsets.UTF_8))
        assertTrue(entries.size >= 2)
        assertEquals(entries.map { it.versionCode }.sortedDescending(), entries.map { it.versionCode })
        assertEquals(27, entries.first().versionCode)
        assertEquals("0.1.26", entries.first().version)
        val current = entries.first().changes
        assertEquals(
            listOf(
                "新增 Web 游戏通用退出桥：游戏自己的退出按钮可在完成确认和保存后直接返回启动器，不再需要先按系统返回键",
                "系统返回键仍打开启动器暂停菜单；未接入退出桥的旧 Web 游戏及原生运行时的行为保持不变",
                "Web 与 Flash 游戏运行期间保持屏幕常亮，不再因系统空闲自动熄屏；退出或切到后台后恢复正常休眠",
                "新增 Bounce 原生游戏：数据包直接包含解包后的游戏资源，安装后即可游玩，游戏在独立进程中运行",
                "Bounce 改用通用模式触控：保留方向键与 OK，左上角返回、右上角震动与键盘开关；数字键盘可输入原版作弊码",
                "主操作键按下触发 12ms 短震（左上与右上开关不触发），切到后台或退出时自动保存进度"
            ),
            current["zh"]
        )
        assertEquals(
            listOf(
                "Added a generic exit bridge for web games: a game's own Quit action can now return to the launcher after its normal confirmation and save flow, without going through the system Back button",
                "System Back still opens the launcher pause menu; existing web games that do not call the bridge and all native runtimes keep their current behavior",
                "Web and Flash games keep the screen on while running, preventing automatic idle sleep; normal sleep behavior returns after exiting or switching away",
                "Added the native Bounce game: its data package now carries the unpacked game directly, so it is ready to play after install and runs in its own process",
                "Bounce now uses generic-mode controls: D-pad and OK, Back in the top-left, and vibration and keyboard switches in the top-right; the numeric keyboard enters the original cheat codes",
                "Main keys give a 12ms short vibration (the top-left and top-right switches do not), and progress is saved automatically when sent to the background or closed"
            ),
            current["en"]
        )
        assertTrue(entries.all { it.lines(AppLanguage.EN).isNotEmpty() && it.lines(AppLanguage.ZH).isNotEmpty() })
    }

    private fun locateAsset(name: String): File {
        var dir = File(System.getProperty("user.dir")!!).absoluteFile
        while (true) {
            for (candidate in listOf(
                File(dir, "src/main/assets/$name"),
                File(dir, "app/src/main/assets/$name")
            )) {
                if (candidate.isFile) return candidate
            }
            dir = dir.parentFile ?: error("cannot locate asset $name")
        }
    }
}
