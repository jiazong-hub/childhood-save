package com.childhoodsave.app

import android.content.res.ColorStateList
import android.graphics.Rect
import android.view.Gravity
import android.view.TouchDelegate
import android.view.View
import android.widget.CheckBox
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout

internal fun MainActivity.myGamesView(): View {
    val installed = catalog.filter { installer.isInstalled(it.id) }
    if (myGamesSelecting) {
        myGamesSelected.retainAll(installed.map { it.id }.toSet())
        if (myGamesSelected.isEmpty()) myGamesSelecting = false
    }

    val outer = FrameLayout(this)
    val (scroll, col) = page()
    addHeader(col, tr("我的游戏"), tr("已安装游戏与本地存档"))
    add(col, storageCard(), 0f, 4f)

    val largeFont = resources.configuration.fontScale >= 1.5f
    val section = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    if (myGamesSelecting) {
        section.addView(
            tv(trf("已选择 {0} 款", myGamesSelected.size), 18f, Palette.TEXT, true),
            LinearLayout.LayoutParams(MATCH, WRAP)
        )
    } else {
        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleRow.addView(
            tv(tr("已安装游戏"), 18f, Palette.TEXT, true),
            LinearLayout.LayoutParams(WRAP, WRAP)
        )
        titleRow.addView(
            titleIconButton(R.drawable.ic_help_outline, tr("使用帮助")) { openSubPage(SubPage.HELP) }
        )
        titleRow.addView(
            titleIconButton(
                R.drawable.ic_folder_open_line,
                tr("本地导入"),
                iconSizeDp = 22f
            ) { pickFile() }
        )
        titleRow.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        val hint = if (installed.isNotEmpty()) tv(tr("长按可多选"), 12f, Palette.TEXT2) else null
        if (hint != null && !largeFont) {
            titleRow.addView(
                hint,
                LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(8f) }
            )
        }
        section.addView(titleRow, LinearLayout.LayoutParams(MATCH, WRAP))
        if (hint != null && largeFont) {
            section.addView(
                hint,
                LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = dp(4f) }
            )
        }
    }
    add(col, section, 4f, 2f)

    if (installed.isEmpty()) {
        add(col, emptyBlock(tr("还没有安装游戏"), tr("从游戏库下载，或本地导入 .csgame")), 18f, 0f)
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
    scroll.setOnScrollChangeListener { _, _, _, _, _ -> closeInstalledSwipeRowsExcept() }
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
    val installed = catalog.count { installer.isInstalled(it.id) }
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
    head.addView(
        tv(trf("已安装游戏占用（{0}款）", installed), 13f, Palette.TEXT),
        LinearLayout.LayoutParams(0, WRAP, 1f)
    )
    head.addView(tv(tr("查看用量  ›"), 12f, Palette.TEXT2))
    card.addView(head)
    card.addView(
        tv(formatSizeOrZero(installer.totalInstalledBytes()), 30f, Palette.TEXT, true)
            .apply { setPadding(0, dp(4f), 0, 0) }
    )
    return card
}

/**
 * 「已安装游戏」标题旁的小图标入口：32dp 可见圆形、
 * 24dp 线条图标、48dp 触控热区（通过 TouchDelegate 扩展），读屏名称使用 description。
 */
private fun MainActivity.titleIconButton(
    iconRes: Int,
    description: String,
    iconSizeDp: Float = 24f,
    onClick: () -> Unit
): View {
    val button = FrameLayout(this).apply {
        contentDescription = description
        isClickable = true
        isFocusable = true
        background = rippleBackground(Palette.CHIP, 16f, null, withAlpha(Palette.TEXT, 0x24))
        setOnClickListener { onClick() }
        attachPressScale()
    }
    button.addView(
        ImageView(this).apply {
            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(Palette.TEXT)
            scaleType = ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        },
        FrameLayout.LayoutParams(dp(iconSizeDp), dp(iconSizeDp), Gravity.CENTER)
    )
    return FrameLayout(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(48f), dp(48f))
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        addView(button, FrameLayout.LayoutParams(dp(32f), dp(32f), Gravity.CENTER))
        addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
            view.touchDelegate = TouchDelegate(Rect(0, 0, view.width, view.height), button)
        }
    }
}

private fun MainActivity.selectionBar(): View {
    val largeFont = resources.configuration.fontScale >= 1.5f
    val bar = LinearLayout(this).apply {
        orientation = if (largeFont) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        gravity = if (largeFont) Gravity.CENTER_VERTICAL else Gravity.CENTER_VERTICAL
        setPadding(dp(16f), dp(10f), dp(16f), dp(10f))
        background = rounded(Palette.CARD, 16f, Palette.DIVIDER)
    }
    val count = tv(trf("已选 {0} 项", myGamesSelected.size), 14f, Palette.TEXT, true)
    val cancel = actionIconButton(R.drawable.ic_action_cancel, tr("取消"), ActionIconTone.NEUTRAL) {
        exitMyGamesSelection()
    }
    val uninstall = actionIconButton(R.drawable.ic_action_uninstall, tr("卸载"), ActionIconTone.DANGER) {
        confirmUninstallSelected()
    }
    if (largeFont) {
        bar.addView(count)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
        }
        row.addView(cancel)
        row.addView(
            uninstall,
            LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(4f) }
        )
        bar.addView(row, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(8f) })
    } else {
        bar.addView(count, LinearLayout.LayoutParams(0, WRAP, 1f))
        bar.addView(cancel)
        bar.addView(
            uninstall,
            LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(4f) }
        )
    }
    return bar
}

private fun MainActivity.installedRow(game: GameInfo, selecting: Boolean, selected: Boolean): View {
    val version = installer.installedVersion(game.id) ?: game.version
    val versionLine = trf("v{0} · 安装占用 {1}", version, formatSize(installer.gameDir(game.id).treeSize()))
    val onRowClick: () -> Unit = if (selecting) {
        { toggleMyGamesSelection(game.id) }
    } else {
        { showDetail(game) }
    }
    fun styleRow(row: LinearLayout) {
        row.isClickable = true
        row.isSelected = selected
        row.background = rippleBackground(
            // Opaque page colour: while the foreground slides it must cover the reveal layer.
            if (selected) Palette.CHIP else Palette.BG,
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
        info.addView(tv(tr("离线可玩"), 12f, Palette.SUCCESS).apply { setPadding(0, dp(3f), 0, 0) })
        return info
    }

    fun startAction(): View =
        actionIconButton(R.drawable.ic_action_play, "${tr("开始游戏")} ${game.title}", ActionIconTone.PRIMARY) {
            launchGame(game.id)
        }

    val foreground: View = if (resources.configuration.fontScale >= 1.5f) {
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
                startAction(),
                LinearLayout.LayoutParams(WRAP, WRAP).apply {
                    topMargin = dp(2f)
                    gravity = Gravity.END
                }
            )
        }
        stacked
    } else {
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
        if (!selecting) row.addView(startAction())
        row
    }
    if (selecting) return foreground

    // Swipe-only reveal: the foreground owns the drag, the trailing trash button only acts on tap.
    // The reveal is exactly the compact action column: no decorative panel, and the
    // uninstall icon lines up with the play buttons in the other rows.
    val revealWidth = dp(INSTALLED_ROW_REVEAL_WIDTH_DP)
    val delete = actionIconButton(
        R.drawable.ic_action_uninstall,
        "${tr("卸载")} ${game.title}",
        ActionIconTone.DANGER
    ) {
        closeInstalledSwipeRowsExcept()
        confirmUninstall(game)
    }
    val actionLayer = FrameLayout(this).apply {
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        addView(delete, FrameLayout.LayoutParams(dp(48f), dp(48f), Gravity.CENTER))
    }
    val reveal = SwipeRevealRow(this, foreground, actionLayer, revealWidth)
    reveal.onWillInteract = { closeInstalledSwipeRowsExcept(it) }
    reveal.onOpened = { openInstalledSwipeRow = it }
    reveal.onClosed = { if (openInstalledSwipeRow === it) openInstalledSwipeRow = null }
    return reveal
}

/** Collapse any revealed row when scrolling, touching another row, changing tab, or confirming uninstall. */
internal fun MainActivity.closeInstalledSwipeRowsExcept(keep: SwipeRevealRow? = null) {
    val open = openInstalledSwipeRow
    if (open != null && open !== keep) {
        open.close()
        openInstalledSwipeRow = null
    }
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
    val title = if (singleTitle != null) trf("卸载 {0}？", singleTitle) else trf("卸载 {0} 款游戏？", ids.size)
    val message = if (ids.size == 1) {
        tr("将删除游戏包，默认保留存档与收藏。")
    } else {
        trf("将删除所选 {0} 款游戏的游戏包，默认保留每个游戏的存档与收藏。", ids.size)
    }
    showThemedDialog(
        title = title,
        message = message,
        positive = tr("卸载"),
        negative = tr("取消"),
        onPositive = {
            var count = 0
            for (id in ids) {
                if (installer.isInstalled(id)) {
                    installer.uninstall(id)
                    count++
                }
            }
            catalog = Catalog.load(this, installer)
            refreshGameUpdateState()
            myGamesSelecting = false
            myGamesSelected.clear()
            toast(trf("已卸载 {0} 款游戏", count))
            setTab(1)
        }
    )
}
