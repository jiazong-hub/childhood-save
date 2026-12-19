package com.childhoodsave.app

import android.view.Gravity
import java.io.File
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import com.childhoodsave.app.theme.ThemeManager
import com.childhoodsave.app.theme.ThemePalette

/**
 * 设置页：主题、通用、关于。
 * 独立文件，避免 MainActivity 继续膨胀。
 */

internal fun MainActivity.applyTheme(theme: ThemePalette) {
    ThemeManager.select(this, theme)
    recreate()
    @Suppress("DEPRECATION")
    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
}

internal fun MainActivity.settingsView(): View {
    val (scroll, col) = page()
    addHeader(col, "设置", "外观与应用信息")

    add(col, sectionLabel("外观"), 2f, 2f)
    add(col, infoRow("主题", ThemeManager.current.name) {
        showThemePicker { applyTheme(it) }
    })

    add(col, sectionLabel("应用信息"), 12f, 2f)
    val version = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
    add(col, infoRow("关于童年存档", version) { openSubPage(SubPage.ABOUT) })
    return scroll
}

internal fun MainActivity.showStorageUsage() {
    val expectedTab = currentTab
    Thread {
        val installed = File(filesDir, "games").treeSize()
        val saves = File(filesDir, "saves").treeSize()
        val cache = cacheDir.treeSize()
        val covers = File(cacheDir, "game-covers").treeSize()
        runOnUiThread {
            if (!isFinishing && !isDestroyed && currentTab == expectedTab) {
                showThemedDialog(
                    "存储用量",
                    "已安装游戏包  ${formatSizeOrZero(installed)}\n" +
                        "独立游戏存档  ${formatSizeOrZero(saves)}\n" +
                        "应用缓存  ${formatSizeOrZero(cache)}（含目录封面 ${formatSizeOrZero(covers)}）",
                    neutral = if (covers > 0) "清理封面" else null,
                    onNeutral = { confirmCoverCleanup() }
                )
            }
        }
    }.start()
}

private fun MainActivity.confirmCoverCleanup() {
    showThemedDialog(
        "清理目录封面",
        "将删除下载的目录封面。下次联网浏览时可重新下载。已安装游戏的封面和存档仍可使用。",
        positive = "清理",
        negative = "取消",
        onPositive = {
            GameCovers.clearCache(this) { cleared, failed ->
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        val details = if (failed == 0) "" else "，$failed 张未能清理"
                        toast("已清理 $cleared 张缓存封面$details")
                    }
                }
            }
        }
    )
}

internal fun MainActivity.sectionLabel(text: String): View =
    tv(text, 12f, Palette.TEXT2, true).apply { setPadding(0, dp(4f), 0, 0) }
