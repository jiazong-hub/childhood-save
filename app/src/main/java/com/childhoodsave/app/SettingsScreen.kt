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

private const val SETTINGS_INFO_ROW_MIN_HEIGHT_DP = 52f
private const val SETTINGS_SECTION_LABEL_MIN_HEIGHT_SP = 21f

private fun MainActivity.settingsInfoRow(
    title: String,
    value: String,
    showUpdateDot: Boolean = false,
    onClick: () -> Unit
): View = infoRow(title, value, showUpdateDot, SETTINGS_INFO_ROW_MIN_HEIGHT_DP, onClick)

internal fun MainActivity.applyTheme(theme: ThemePalette) {
    ThemeManager.select(this, theme)
    recreate()
    @Suppress("DEPRECATION")
    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
}

internal fun MainActivity.settingsView(): View {
    val (scroll, col) = page()
    addHeader(col, tr("设置"), tr("外观与应用信息"))

    add(col, sectionLabel(tr("外观")), 2f, 2f)
    add(col, settingsInfoRow(tr("主题"), themeDisplayName(ThemeManager.current.id)) {
        showThemePicker { applyTheme(it) }
    })
    val languageSummary = when (LanguageManager.selected(this)) {
        LanguageManager.CHINESE -> "简体中文"
        LanguageManager.ENGLISH -> "English"
        else -> tr("跟随系统")
    }
    add(col, settingsInfoRow(tr("语言"), languageSummary) {
        showLanguagePicker { value ->
            LanguageManager.setSelected(this, value)
            recreate()
        }
    })

    add(col, sectionLabel(tr("下载设置")), 12f, 2f)
    add(
        col,
        settingsInfoRow(tr("数据源"), DownloadSourceSettings.selected(this).label()) {
            showDownloadSourcePicker { value ->
                DownloadSourceSettings.setSelected(this, value)
                recreate()
            }
        }
    )

    add(col, sectionLabel(tr("应用信息")), 12f, 2f)
    val version = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
    val pendingUpdate = UpdateState.launcherUpdate
    if (UpdateClient.isConfigured) {
        add(
            col,
            settingsInfoRow(
                tr("检查更新"),
                if (pendingUpdate != null) trf("发现新版本 {0}", pendingUpdate.name) else trf("当前版本 {0}", version),
                showUpdateDot = pendingUpdate != null
            ) { UpdateClient.check(this) }
        )
    }
    val localHistory = Changelog.loadLauncher(applicationContext)
        .filter { it.versionCode <= BuildConfig.VERSION_CODE }
    val launcherHistory = Changelog.merge(localHistory, pendingUpdate?.changelog.orEmpty())
    if (launcherHistory.isNotEmpty()) {
        add(col, settingsInfoRow(tr("更新日志"), tr("查看")) {
            showThemedDialog(tr("更新日志"), Changelog.format(launcherHistory), compact = true)
        })
    }
    add(col, settingsInfoRow(tr("分享"), tr("分享链接或二维码")) { showShareDialog() })
    add(col, settingsInfoRow(tr("关于"), version) { openSubPage(SubPage.ABOUT) })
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
                    tr("存储用量"),
                    trf(
                        "已安装游戏包  {0}\n独立游戏存档  {1}\n应用缓存  {2}（含目录封面 {3}）",
                        formatSizeOrZero(installed),
                        formatSizeOrZero(saves),
                        formatSizeOrZero(cache),
                        formatSizeOrZero(covers)
                    ),
                    neutral = if (covers > 0) tr("清理封面") else null,
                    onNeutral = { confirmCoverCleanup() }
                )
            }
        }
    }.start()
}

private fun MainActivity.confirmCoverCleanup() {
    showThemedDialog(
        tr("清理目录封面"),
        tr("将删除下载的目录封面。下次联网浏览时可重新下载。已安装游戏的封面和存档仍可使用。"),
        positive = tr("清理"),
        negative = tr("取消"),
        onPositive = {
            GameCovers.clearCache(this) { cleared, failed ->
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        val details = if (failed == 0) "" else trf("，{0} 张未能清理", failed)
                        toast(trf("已清理 {0} 张缓存封面{1}", cleared, details))
                    }
                }
            }
        }
    )
}

internal fun MainActivity.sectionLabel(text: String): View =
    tv(text, 12f, Palette.TEXT2, true).apply {
        setPadding(0, dp(4f), 0, 0)
        setMinHeight(
            android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_SP,
                SETTINGS_SECTION_LABEL_MIN_HEIGHT_SP,
                resources.displayMetrics
            ).toInt()
        )
    }

internal fun themeDisplayName(themeId: String): String = tr(
    when (themeId) {
        "warm" -> "暖米白"
        "sage" -> "鼠尾草绿"
        "blue" -> "雾霾蓝"
        "mauve" -> "藕荷"
        "graphite" -> "石墨"
        else -> "暖米白"
    }
)
