package com.childhoodsave.app

import android.graphics.Color
import android.content.res.ColorStateList
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout

internal fun MainActivity.showDetail(game: GameInfo) {
    rememberTabScroll()
    currentDetail = game
    content.removeAllViews()
    val (scroll, col) = page()

    val top = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val back = backButton { setTab(currentTab) }
    top.addView(back, LinearLayout.LayoutParams(dp(48f), dp(48f)).apply { rightMargin = dp(4f) })
    top.addView(tv("游戏详情", 22f, Palette.TEXT, true), LinearLayout.LayoutParams(0, WRAP, 1f))
    val favorite = isFavorite(game.id)
    // 与底栏「收藏」使用同一套 24dp 矢量心形，不再用字体字符「♡ / ♥」。
    val favoriteIcon = ImageView(this).apply {
        setImageResource(if (favorite) R.drawable.ic_nav_favorites_filled else R.drawable.ic_nav_favorites)
        imageTintList = ColorStateList.valueOf(if (favorite) Palette.PRIMARY else Palette.TEXT2)
        scaleType = ImageView.ScaleType.CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    val favoriteButton = FrameLayout(this).apply {
        minimumWidth = dp(48f)
        minimumHeight = dp(48f)
        contentDescription = if (favorite) "取消收藏 ${game.title}" else "收藏 ${game.title}"
        isSelected = favorite
        if (Build.VERSION.SDK_INT >= 30) stateDescription = if (favorite) "已收藏" else "未收藏"
        background = rippleBackground(Palette.CHIP, 24f, null, withAlpha(Palette.TEXT, 0x30))
        isClickable = true
    }
    favoriteButton.addView(
        favoriteIcon,
        FrameLayout.LayoutParams(dp(24f), dp(24f), Gravity.CENTER)
    )
    fun syncFavoriteButton(nowFavorite: Boolean) {
        favoriteIcon.setImageResource(
            if (nowFavorite) R.drawable.ic_nav_favorites_filled else R.drawable.ic_nav_favorites
        )
        favoriteIcon.imageTintList =
            ColorStateList.valueOf(if (nowFavorite) Palette.PRIMARY else Palette.TEXT2)
        favoriteButton.contentDescription =
            if (nowFavorite) "取消收藏 ${game.title}" else "收藏 ${game.title}"
        favoriteButton.isSelected = nowFavorite
        if (Build.VERSION.SDK_INT >= 30) {
            favoriteButton.stateDescription = if (nowFavorite) "已收藏" else "未收藏"
        }
    }
    favoriteButton.setOnClickListener {
        toggleFavorite(game.id)
        val nowFavorite = isFavorite(game.id)
        syncFavoriteButton(nowFavorite)
        favoriteButton.animateFavoritePop()
        toast(if (nowFavorite) "已收藏 ${game.title}" else "已取消收藏 ${game.title}")
    }
    top.addView(favoriteButton, LinearLayout.LayoutParams(dp(48f), dp(48f)))
    add(col, top, 0f, 14f)

    col.addView(
        gameCoverView(game, 16f, fitAspect = true),
        LinearLayout.LayoutParams(MATCH, dp(200f))
    )

    add(col, tv(game.title, 30f, Palette.TEXT, true), 18f, 0f)
    add(col, tv(metaLine(game), 13f, Palette.TEXT2), 6f, 0f)

    val installed = installer.isInstalled(game.id)
    val installedVersion = installer.installedVersion(game.id)?.takeIf { it.isNotBlank() }
    val installBytes = if (installed) installer.gameDir(game.id).treeSize() else null
    val downloadBytes = game.download?.bytes
    val stats = listOf(
        (game.year.takeIf { it > 0 }?.toString() ?: "—") to "发行年份",
        (installedVersion ?: "未安装") to "已安装版本",
        when {
            installed -> formatSize(installBytes ?: 0L) to "安装占用"
            downloadBytes != null -> formatSize(downloadBytes) to "下载大小"
            else -> game.version to "游戏版本"
        }
    )
    if (resources.configuration.fontScale >= 1.5f) {
        // 大字体：统计卡改为 2 + 1 两行，避免三列里标签和数值被挤成多行。
        val firstRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        firstRow.addView(statCard(stats[0].first, stats[0].second), weightLp())
        firstRow.addView(statCard(stats[1].first, stats[1].second), weightLp())
        add(col, firstRow, 14f, 8f)
        add(col, statCard(stats[2].first, stats[2].second), 0f, 16f)
    } else {
        val statRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        stats.forEach { stat -> statRow.addView(statCard(stat.first, stat.second), weightLp()) }
        add(col, statRow, 14f, 16f)
    }

    val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    actions.addView(
        actionButton(gameActionLabel(installed, game.download != null, game.builtin)) {
            if (installer.isInstalled(game.id)) launchGame(game.id) else install(game)
        },
        LinearLayout.LayoutParams(0, WRAP, 1f)
    )
    if (installed) {
        actions.addView(
            actionButton("卸载", filled = false) { confirmUninstall(game) },
            LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(10f) }
        )
    }
    add(col, actions, 0f, 20f)
    val update = game.download
    if (installed && update != null && update.versionCode > game.versionCode) {
        add(col, actionButton("更新游戏", filled = false) { install(game) }, 0f, 12f)
    }

    add(col, tv("游戏简介", 18f, Palette.TEXT, true), 6f, 6f)
    val introText = game.intro.ifBlank { game.description }.ifBlank { "暂无简介。" }
    add(
        col,
        tv(introText, 14f, Palette.TEXT2).apply { setLineSpacing(0f, 1.4f) },
        0f,
        if (game.highlights.isEmpty()) 14f else 10f
    )
    if (game.highlights.isNotEmpty()) {
        add(col, tv("看点", 12f, Palette.PRIMARY, true), 0f, 4f)
        for (item in game.highlights) {
            add(
                col,
                tv("· $item", 13f, Palette.TEXT2).apply { setLineSpacing(0f, 1.3f) },
                0f,
                2f
            )
        }
        add(col, space(10f), 0f, 0f)
    }

    add(col, infoRow("操作说明", if (game.controls.isBlank()) "查看" else "触屏") {
        showThemedDialog(
            "操作说明",
            game.controls.ifBlank { "暂无操作说明。" }
        )
    })
    add(col, infoRow("存档", if (game.hasSave) "自动保存" else "无存档") {
        showThemedDialog(
            "存档说明",
            if (game.hasSave) {
                "本游戏支持自动保存，退出后进度保留在本地。"
            } else {
                "本游戏没有存档，退出即结束本局。\n这不是数据丢失，是原版规则如此。"
            }
        )
    })
    add(col, infoRow("原作者", game.author.ifBlank { "未知" }) {
        showThemedDialog(
            "版权信息",
            "${game.author.ifBlank { "原作者未知" }}\n原版内容版权归原作者所有，仅用于本地个人收藏与游玩。"
        )
    })
    add(col, infoRow("版本信息", "v${game.version}") {
        showThemedDialog(
            "版本信息",
            versionInfoText(
                version = game.version,
                versionCode = game.versionCode,
                installedVersion = installedVersion,
                downloadBytes = downloadBytes,
                installBytes = installBytes
            )
        )
    })

    content.addView(scroll, FrameLayout.LayoutParams(MATCH, MATCH))
    scroll.animatePageIn(forward = true)
}

private fun MainActivity.statCard(value: String, label: String): android.view.View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(dp(8f), dp(12f), dp(8f), dp(12f))
        background = rounded(Palette.CHIP, 14f)
    }
    card.addView(tv(value, 16f, Palette.TEXT, true).apply { gravity = Gravity.CENTER })
    card.addView(tv(label, 11f, Palette.TEXT2).apply { gravity = Gravity.CENTER })
    return card
}

private fun MainActivity.weightLp(): LinearLayout.LayoutParams =
    LinearLayout.LayoutParams(0, WRAP, 1f).apply { rightMargin = dp(8f) }
