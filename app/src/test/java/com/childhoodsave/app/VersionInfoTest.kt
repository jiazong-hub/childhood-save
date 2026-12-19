package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionInfoTest {

    @Test
    fun actionLabelsFollowTheRealTapAction() {
        assertEquals("开始游戏", gameActionLabel(installed = true, hasDownload = true))
        assertEquals("开始游戏", gameActionLabel(installed = true, hasDownload = false, builtin = true))
        assertEquals("下载", gameActionLabel(installed = false, hasDownload = true))
        assertEquals("本地导入", gameActionLabel(installed = false, hasDownload = false))
        assertEquals("安装示例", gameActionLabel(installed = false, hasDownload = false, builtin = true))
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
}
