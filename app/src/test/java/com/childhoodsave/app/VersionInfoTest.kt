package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionInfoTest {

    @Test
    fun actionLabelsFollowTheRealTapAction() {
        assertEquals("开始游戏", gameActionLabel(installed = true, hasDownload = true))
        assertEquals("开始游戏", gameActionLabel(installed = true, hasDownload = false))
        assertEquals("下载", gameActionLabel(installed = false, hasDownload = true))
        assertEquals("本地导入", gameActionLabel(installed = false, hasDownload = false))
    }

    @Test
    fun versionInfoSeparatesDownloadSizeFromInstallFootprint() {
        val text = versionInfoText(
            version = "1.0.0",
            versionCode = 10000,
            installedVersion = "1.0.0",
            downloadBytes = 796100,
            installBytes = 800000
        )
        assertTrue(text.contains("版本 1.0.0（versionCode 10000）"))
        assertTrue(text.contains("已安装版本 1.0.0"))
        assertTrue(text.contains("下载大小 ${formatSize(796100)}"))
        assertTrue(text.contains("安装占用 ${formatSize(800000)}"))
        assertTrue(text.contains("两者不同"))
    }

    @Test
    fun versionInfoForLocalImportShowsInstallFootprintOnly() {
        val text = versionInfoText(
            version = "1.0.0",
            versionCode = 10000,
            installedVersion = "1.0.0",
            downloadBytes = null,
            installBytes = 700000
        )
        assertTrue(text.contains("安装占用 ${formatSize(700000)}"))
        assertFalse(text.contains("下载大小"))
        assertFalse(text.contains("尚未安装"))
    }

    @Test
    fun versionInfoForCatalogEntryShowsDownloadSizeAndNotInstalled() {
        val text = versionInfoText(
            version = "2.0.0",
            versionCode = 10001,
            installedVersion = null,
            downloadBytes = 123456,
            installBytes = null
        )
        assertTrue(text.contains("尚未安装"))
        assertTrue(text.contains("下载大小 ${formatSize(123456)}"))
        assertFalse(text.contains("安装占用"))
    }

    @Test
    fun uninstalledCatalogEntryShowsAvailableVersionNotAnInstalledVersionClaim() {
        val stats = detailStats(
            year = 2001,
            version = "1.0.1",
            installed = false,
            installedVersion = null,
            downloadBytes = 5_872_025,
            installBytes = null
        )
        assertEquals("2001" to "发行年份", stats[0])
        assertEquals("1.0.1" to "可下载版本", stats[1])
        assertEquals(formatSize(5_872_025) to "下载大小", stats[2])
        assertFalse(stats.any { it.first == "未安装" && it.second == "已安装版本" })
    }

    @Test
    fun installedEntryShowsInstalledVersionAndFootprint() {
        val stats = detailStats(
            year = 2001,
            version = "1.0.1",
            installed = true,
            installedVersion = "1.0.0",
            downloadBytes = 5_872_025,
            installBytes = 6_291_456
        )
        assertEquals("1.0.0" to "已安装版本", stats[1])
        assertEquals(formatSize(6_291_456) to "安装占用", stats[2])
    }

    @Test
    fun installedWithoutVersionNeverClaimsToBeUninstalled() {
        val stats = detailStats(2001, "1.0.1", installed = true, installedVersion = null, downloadBytes = null, installBytes = 0)
        assertEquals("已安装" to "安装状态", stats[1])
    }

    @Test
    fun localEntryWithoutInstallOrDownloadShowsTruthfulStatusAndGameVersion() {
        val stats = detailStats(0, "2.3.0", installed = false, installedVersion = null, downloadBytes = null, installBytes = null)
        assertEquals("—" to "发行年份", stats[0])
        assertEquals("未安装" to "安装状态", stats[1])
        assertEquals("2.3.0" to "游戏版本", stats[2])
    }
}
