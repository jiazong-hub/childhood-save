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
    top.addView(tv(tr("游戏详情"), 22f, Palette.TEXT, true), LinearLayout.LayoutParams(0, WRAP, 1f))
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
        contentDescription = if (favorite) {
            trf("取消收藏 {0}", game.title)
        } else {
            trf("收藏 {0}", game.title)
        }
        isSelected = favorite
        if (Build.VERSION.SDK_INT >= 30) stateDescription = if (favorite) tr("已收藏") else tr("未收藏")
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
            if (nowFavorite) trf("取消收藏 {0}", game.title) else trf("收藏 {0}", game.title)
        favoriteButton.isSelected = nowFavorite
        if (Build.VERSION.SDK_INT >= 30) {
            favoriteButton.stateDescription = if (nowFavorite) tr("已收藏") else tr("未收藏")
        }
    }
    favoriteButton.setOnClickListener {
        toggleFavorite(game.id)
        val nowFavorite = isFavorite(game.id)
        syncFavoriteButton(nowFavorite)
        favoriteButton.animateFavoritePop()
        toast(if (nowFavorite) trf("已收藏 {0}", game.title) else trf("已取消收藏 {0}", game.title))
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
    val stats = detailStats(
        year = game.year,
        version = game.version,
        installed = installed,
        installedVersion = installedVersion,
        downloadBytes = downloadBytes,
        installBytes = installBytes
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

    val actions = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val primaryIcon = when {
        installed -> R.drawable.ic_action_play
        game.download != null -> R.drawable.ic_action_download
        else -> R.drawable.ic_folder_open_line
    }
    val primaryLabel = gameActionLabel(installed, game.download != null)
    actions.addView(
        wideActionIconButton(
            primaryIcon,
            "$primaryLabel ${game.title}",
            if (installed) ActionIconTone.PRIMARY else ActionIconTone.SECONDARY,
            onClick = {
                if (installer.isInstalled(game.id)) launchGame(game.id) else install(game)
            },
            iconDp = 25f
        ),
        // Like the former text action, the main button fills the remaining row width.
        LinearLayout.LayoutParams(0, dp(DETAIL_ACTION_HEIGHT_DP), 1f)
    )
    if (installed) {
        actions.addView(
            wideActionIconButton(
                R.drawable.ic_action_uninstall,
                "${tr("卸载")} ${game.title}",
                ActionIconTone.DANGER,
                widthDp = DETAIL_UNINSTALL_ACTION_WIDTH_DP.toInt(),
                iconDp = 25f,
                onClick = { closeInstalledSwipeRowsExcept(); confirmUninstall(game) }
            ),
            LinearLayout.LayoutParams(dp(DETAIL_UNINSTALL_ACTION_WIDTH_DP), dp(DETAIL_ACTION_HEIGHT_DP)).apply {
                leftMargin = dp(DETAIL_ACTION_GAP_DP)
            }
        )
    }
    add(col, actions, 0f, 20f)

    add(col, tv(tr("游戏简介"), 18f, Palette.TEXT, true), 6f, 6f)
    val introText = game.intro.ifBlank { game.description }.ifBlank { tr("暂无简介。") }
    add(
        col,
        tv(introText, 14f, Palette.TEXT2).apply { setLineSpacing(0f, 1.4f) },
        0f,
        if (game.highlights.isEmpty()) 14f else 10f
    )
    if (game.highlights.isNotEmpty()) {
        add(col, tv(tr("看点"), 12f, Palette.PRIMARY, true), 0f, 4f)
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

    add(col, infoRow(tr("操作说明"), if (game.controls.isBlank()) tr("查看") else tr("触屏")) {
        showThemedDialog(
            tr("操作说明"),
            game.controls.ifBlank { tr("暂无操作说明。") }
        )
    })
    add(col, infoRow(tr("存档"), if (game.hasSave) tr("自动保存") else tr("无存档")) {
        showThemedDialog(
            tr("存档说明"),
            if (game.hasSave) {
                tr("本游戏支持自动保存，退出后进度保留在本地。")
            } else {
                tr("本游戏没有存档，退出即结束本局。\n这不是数据丢失，是原版规则如此。")
            }
        )
    })
    add(col, infoRow(tr("原作者"), game.author.ifBlank { tr("未知") }) {
        showThemedDialog(
            tr("版权信息"),
            trf(
                "{0}\n原版内容版权归原作者所有，仅用于本地个人收藏与游玩。",
                game.author.ifBlank { tr("原作者未知") }
            )
        )
    })
    val baseProject = game.base.trim()
    val baseUrl = BaseCredit.githubUrl(baseProject)
    if (baseUrl != null) {
        add(col, infoRow(tr("参考底座"), baseProject) { openExternalUrl(baseUrl) })
    } else {
        add(col, infoRow(tr("参考底座"), baseProject.ifBlank { tr("无") }))
    }
    add(col, infoRow(tr("版本信息"), "v${game.version}") {
        showThemedDialog(
            tr("版本信息"),
            versionInfoText(
                version = game.version,
                versionCode = game.versionCode,
                installedVersion = installedVersion,
                downloadBytes = downloadBytes,
                installBytes = installBytes
            )
        )
    })
    if (installed && OnlineCatalog.configured) {
        val newer = UpdateState.gameUpdates[game.id]
        val updateLabel = when {
            newer != null -> trf("发现新版本 {0}", newer.version)
            game.download == null -> tr("无在线版本")
            else -> tr("已是最新")
        }
        add(
            col,
            infoRow(tr("检查更新"), updateLabel, showUpdateDot = newer != null) {
                checkGameUpdate(game.id)
            }
        )
    }
    if (game.changelog.isNotEmpty()) {
        add(col, infoRow(tr("更新日志"), tr("查看")) {
            showThemedDialog(tr("更新日志"), Changelog.format(game.changelog), compact = true)
        })
    }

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
