package com.childhoodsave.app

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.FrameLayout
import android.widget.LinearLayout

internal fun MainActivity.myGamesView(): View {
    val installed = catalog.filter { installer.isInstalled(it.id) }
    if (myGamesSelecting) {
        myGamesSelected.retainAll(installed.map { it.id }.toSet())
        if (myGamesSelected.isEmpty()) myGamesSelecting = false
    }

    val outer = FrameLayout(this)
    val (scroll, col) = page()
    addHeader(col, "我的游戏", "已安装游戏与本地存档")
    add(col, storageCard(), 0f, 10f)

    if (!myGamesSelecting) {
        // 使用帮助与本地导入放在同一行，两个都是等宽次级按钮。
        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        actions.addView(
            actionButton("使用帮助", filled = false) { openSubPage(SubPage.HELP) },
            LinearLayout.LayoutParams(0, WRAP, 1f)
        )
        actions.addView(
            actionButton("本地导入", filled = false) { pickFile() },
            LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(10f) }
        )
        add(col, actions, 0f, 4f)
    }

    val section = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    if (myGamesSelecting) {
        section.addView(
            tv("已选择 ${myGamesSelected.size} 款", 18f, Palette.TEXT, true),
            LinearLayout.LayoutParams(0, WRAP, 1f)
        )
    } else {
        section.addView(
            tv("已安装游戏", 18f, Palette.TEXT, true),
            LinearLayout.LayoutParams(0, WRAP, 1f)
        )
        if (installed.isNotEmpty()) {
            section.addView(tv("长按可多选", 12f, Palette.TEXT2))
        }
    }
    add(col, section, 10f, 8f)

    if (installed.isEmpty()) {
        add(col, emptyBlock("还没有安装游戏", "从游戏库下载，或本地导入 .csgame"), 18f, 0f)
    } else {
        for (game in installed) {
            add(
                col,
                installedRow(game, selecting = myGamesSelecting, selected = game.id in myGamesSelected),
                4f, 0f
            )
            addDivider(col)
        }
    }
    if (myGamesSelecting) {
        // 给底部操作条留位置，最后一行可以完整滚出来。
        col.addView(View(this), LinearLayout.LayoutParams(1, dp(92f)))
    }

    outer.addView(scroll, FrameLayout.LayoutParams(MATCH, MATCH))
    if (myGamesSelecting) {
        outer.addView(
            selectionBar(),
            FrameLayout.LayoutParams(MATCH, WRAP, Gravity.BOTTOM).apply {
                leftMargin = dp(12f)
                rightMargin = dp(12f)
                bottomMargin = dp(10f)
            }
        )
    }
    return outer
}

private fun MainActivity.storageCard(): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18f), dp(16f), dp(18f), dp(16f))
        background = rippleBackground(Palette.CARD, 16f, null, withAlpha(Palette.TEXT, 0x1F))
        isClickable = true
        setOnClickListener { showStorageUsage() }
    }
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(tv("已安装游戏占用", 13f, Palette.TEXT), LinearLayout.LayoutParams(0, WRAP, 1f))
    head.addView(tv("查看用量  ›", 12f, Palette.TEXT2))
    card.addView(head)
    card.addView(
        tv(formatSizeOrZero(installer.totalInstalledBytes()), 30f, Palette.TEXT, true)
            .apply { setPadding(0, dp(4f), 0, 0) }
    )
    val installed = catalog.count { installer.isInstalled(it.id) }
    card.addView(
        tv("已安装 $installed 款 · 离线可玩", 12.5f, Palette.TEXT2)
            .apply { setPadding(0, dp(6f), 0, 0) }
    )
    return card
}

private fun MainActivity.selectionBar(): View {
    val largeFont = resources.configuration.fontScale >= 1.5f
    val bar = LinearLayout(this).apply {
        orientation = if (largeFont) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        gravity = if (largeFont) Gravity.CENTER_VERTICAL else Gravity.CENTER_VERTICAL
        setPadding(dp(16f), dp(10f), dp(16f), dp(10f))
        background = rounded(Palette.CARD, 16f, Palette.DIVIDER)
    }
    val count = tv("已选 ${myGamesSelected.size} 项", 14f, Palette.TEXT, true)
    val cancel = actionButton("取消", filled = false) { exitMyGamesSelection() }
    val uninstall = actionButton("卸载") { confirmUninstallSelected() }
    if (largeFont) {
        bar.addView(count)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(cancel, LinearLayout.LayoutParams(0, WRAP, 1f))
        row.addView(
            uninstall,
            LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(10f) }
        )
        bar.addView(row, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(8f) })
    } else {
        bar.addView(count, LinearLayout.LayoutParams(0, WRAP, 1f))
        bar.addView(cancel)
        bar.addView(
            uninstall,
            LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(8f) }
        )
    }
    return bar
}

private fun MainActivity.installedRow(game: GameInfo, selecting: Boolean, selected: Boolean): View {
    val version = installer.installedVersion(game.id) ?: game.version
    val versionLine = "v$version · 安装占用 ${formatSize(installer.gameDir(game.id).treeSize())}"
    val onRowClick: () -> Unit = if (selecting) {
        { toggleMyGamesSelection(game.id) }
    } else {
        { showDetail(game) }
    }
    fun styleRow(row: LinearLayout) {
        row.isClickable = true
        row.isSelected = selected
        row.background = rippleBackground(
            if (selected) Palette.CHIP else Color.TRANSPARENT,
            14f,
            null,
            withAlpha(Palette.TEXT, 0x1F)
        )
        row.setOnClickListener { onRowClick() }
        row.setOnLongClickListener {
            if (selecting) toggleMyGamesSelection(game.id)
            else enterMyGamesSelection(game.id)
            true
        }
    }
    fun addSelectionCheckbox(row: LinearLayout) {
        if (!selecting) return
        val check = CheckBox(this).apply {
            isChecked = selected
            isClickable = false
            isFocusable = false
            buttonTintList = ColorStateList.valueOf(Palette.PRIMARY)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        row.addView(
            check,
            LinearLayout.LayoutParams(dp(48f), dp(48f)).apply { rightMargin = dp(4f) }
        )
    }
    fun infoView(): LinearLayout {
        val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        info.addView(tv(game.title, 16f, Palette.TEXT, true))
        info.addView(
            tv(versionLine, 12f, Palette.TEXT2)
                .apply { setPadding(0, dp(3f), 0, 0) }
        )
        info.addView(tv("离线可玩", 12f, Palette.SUCCESS).apply { setPadding(0, dp(3f), 0, 0) })
        return info
    }

    if (resources.configuration.fontScale >= 1.5f) {
        val stacked = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10f), 0, dp(10f))
        }
        styleRow(stacked)
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        addSelectionCheckbox(top)
        top.addView(gameCoverView(game, 12f), LinearLayout.LayoutParams(dp(60f), dp(60f)))
        top.addView(
            infoView(),
            LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(12f) }
        )
        stacked.addView(top, LinearLayout.LayoutParams(MATCH, WRAP))
        if (!selecting) {
            stacked.addView(
                actionButton("开始游戏") { launchGame(game.id) },
                LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(10f) }
            )
        }
        return stacked
    }

    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(10f), 0, dp(10f))
    }
    styleRow(row)
    addSelectionCheckbox(row)
    row.addView(gameCoverView(game, 12f), LinearLayout.LayoutParams(dp(64f), dp(64f)))
    val lp = LinearLayout.LayoutParams(0, WRAP, 1f)
    lp.leftMargin = dp(12f)
    lp.rightMargin = dp(10f)
    row.addView(infoView(), lp)
    if (!selecting) {
        // 默认只保留「开始游戏」，与游戏库的卡片一致；卸载收进长按多选。
        row.addView(actionButton("开始游戏") { launchGame(game.id) })
    }
    return row
}

internal fun MainActivity.enterMyGamesSelection(id: String) {
    myGamesSelecting = true
    myGamesSelected.clear()
    myGamesSelected.add(id)
    setTab(1)
}

internal fun MainActivity.toggleMyGamesSelection(id: String) {
    if (!myGamesSelected.remove(id)) myGamesSelected.add(id)
    if (myGamesSelected.isEmpty()) myGamesSelecting = false
    setTab(1)
}

internal fun MainActivity.exitMyGamesSelection() {
    myGamesSelecting = false
    myGamesSelected.clear()
    setTab(1)
}

private fun MainActivity.confirmUninstallSelected() {
    val ids = myGamesSelected.toList()
    if (ids.isEmpty()) return
    val singleTitle = ids.singleOrNull()?.let { id -> catalog.firstOrNull { it.id == id }?.title }
    val title = if (singleTitle != null) "卸载 $singleTitle？" else "卸载 ${ids.size} 款游戏？"
    val message = if (ids.size == 1) {
        "将删除游戏包，默认保留存档与收藏。"
    } else {
        "将删除所选 ${ids.size} 款游戏的游戏包，默认保留每个游戏的存档与收藏。"
    }
    showThemedDialog(
        title = title,
        message = message,
        positive = "卸载",
        negative = "取消",
        onPositive = {
            var count = 0
            for (id in ids) {
                if (installer.isInstalled(id)) {
                    installer.uninstall(id)
                    count++
                }
            }
            catalog = Catalog.load(this, installer)
            myGamesSelecting = false
            myGamesSelected.clear()
            toast("已卸载 $count 款游戏")
            setTab(1)
        }
    )
}
