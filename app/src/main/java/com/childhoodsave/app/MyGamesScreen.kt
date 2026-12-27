package com.childhoodsave.app

import android.content.res.ColorStateList
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.util.TypedValue
import android.view.Gravity
import android.view.TouchDelegate
import android.view.View
import android.widget.CheckBox
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

internal fun MainActivity.myGamesView(): View {
    val installed = catalog.filter { installer.isInstalled(it.id) }
    myGamesPlaytimeTotalView = null
    myGamesStorageValueView = null
    myGamesPlaytimeRowViews.clear()
    myGamesSelectionHeaderView = null
    myGamesSelectionBarCountView = null
    myGamesSelectAllView = null
    myGamesSelectionRows.clear()
    myGamesSelectionChecks.clear()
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
        myGamesSelectionHeaderView =
            tv(trf("已选择 {0} 款", myGamesSelected.size), 18f, Palette.TEXT, true)
        section.addView(myGamesSelectionHeaderView, LinearLayout.LayoutParams(MATCH, WRAP))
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

private const val CARD_VALUE_MAX_SP = 20f
private const val CARD_VALUE_MIN_SP = 12f
private const val CARD_LABEL_MIN_HEIGHT_SP = 19f
private const val CARD_VALUE_MIN_HEIGHT_SP = 33f

private fun MainActivity.storageCard(): View {
    val installed = catalog.count { installer.isInstalled(it.id) }
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.TOP
        setPadding(dp(18f), dp(16f), dp(18f), dp(16f))
        background = rippleBackground(Palette.CARD, 16f, null, withAlpha(Palette.TEXT, 0x1F))
        isClickable = true
        setOnClickListener { showStorageUsage() }
    }

    val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    left.addView(
        tv(trf("已安装占用（{0}款）", installed), 13f, Palette.TEXT).apply {
            setMinHeight(
                TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, CARD_LABEL_MIN_HEIGHT_SP, resources.displayMetrics
                ).toInt()
            )
        }
    )
    val storageValue = tv(formatSizeOrZero(installer.totalInstalledBytes()), CARD_VALUE_MAX_SP, Palette.TEXT, true)
        .apply {
            setPadding(0, dp(4f), 0, 0)
            maxLines = 1
            setMinHeight(
                TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, CARD_VALUE_MIN_HEIGHT_SP, resources.displayMetrics
                ).toInt()
            )
        }
    left.addView(storageValue, LinearLayout.LayoutParams(MATCH, WRAP))
    myGamesStorageValueView = storageValue

    val divider = View(this).apply { setBackgroundColor(Palette.DIVIDER) }
    val right = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14f), 0, 0, 0)
    }
    right.addView(
        tv(tr("已游玩时间"), 13f, Palette.TEXT).apply {
            setMinHeight(
                TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, CARD_LABEL_MIN_HEIGHT_SP, resources.displayMetrics
                ).toInt()
            )
        }
    )
    val playedValue = tv(playtimeValueText(playtimeStore.totalMilliseconds()), CARD_VALUE_MAX_SP, Palette.TEXT, true)
        .apply {
            setPadding(0, dp(4f), 0, 0)
            maxLines = 1
            setMinHeight(
                TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, CARD_VALUE_MIN_HEIGHT_SP, resources.displayMetrics
                ).toInt()
            )
        }
    right.addView(playedValue, LinearLayout.LayoutParams(MATCH, WRAP))
    myGamesPlaytimeTotalView = playedValue
    val alignValueBaselines = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
        alignCardValueBaselines(storageValue, playedValue)
    }
    storageValue.addOnLayoutChangeListener(alignValueBaselines)
    playedValue.addOnLayoutChangeListener(alignValueBaselines)

    // 42:58 columns give the longer time value room without wrapping the short left label.
    card.addView(left, LinearLayout.LayoutParams(0, WRAP, 42f))
    card.addView(
        divider,
        LinearLayout.LayoutParams(dp(1f), dp(48f)).apply {
            gravity = Gravity.CENTER_VERTICAL
            leftMargin = dp(8f)
            rightMargin = dp(2f)
        }
    )
    card.addView(right, LinearLayout.LayoutParams(0, WRAP, 58f))
    card.post { applySharedCardValueSize() }
    return card
}

/** Both value texts share one size: if either does not fit, both shrink together. */
private fun MainActivity.applySharedCardValueSize() {
    val left = myGamesStorageValueView ?: return
    val right = myGamesPlaytimeTotalView ?: return
    if (left.width <= 0 || right.width <= 0) return
    val fitSlack = dp(4f)
    val leftAvailable = (left.width - left.paddingLeft - left.paddingRight - fitSlack).coerceAtLeast(0)
    val rightAvailable = (right.width - right.paddingLeft - right.paddingRight - fitSlack).coerceAtLeast(0)
    // Measure with copies: mutating TextView.paint directly would make TextView.setTextSize()
    // believe the size is already applied and skip the requested relayout.
    val leftPaint = Paint(left.paint)
    val rightPaint = Paint(right.paint)
    var size = CARD_VALUE_MAX_SP
    while (true) {
        val px = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, size, resources.displayMetrics)
        leftPaint.textSize = px
        rightPaint.textSize = px
        val leftFits = leftPaint.measureText(left.text?.toString().orEmpty()) <= leftAvailable
        val rightFits = rightPaint.measureText(right.text?.toString().orEmpty()) <= rightAvailable
        if ((leftFits && rightFits) || size <= CARD_VALUE_MIN_SP) break
        size -= 1f
    }
    left.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
    right.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
    alignCardValueBaselines(left, right)
}

/**
 * CJK fallback glyphs can give the right value a taller line box than Latin size text.
 * Align the two value baselines by a tiny visual-only offset after layout, without
 * changing label alignment or either column's font size.
 */
private fun alignCardValueBaselines(left: TextView, right: TextView) {
    if (left.baseline <= 0 || right.baseline <= 0) return
    val delta = (right.baseline - left.baseline).toFloat()
    if (kotlin.math.abs(left.translationY - delta) > 0.5f) left.translationY = delta
}

private fun MainActivity.playtimeValueText(ms: Long): String {
    val parts = paddedPlaytime(ms)
    return trf("{0}天{1}小时{2}分钟", parts.days, parts.hours, parts.minutes)
}

private fun MainActivity.playtimeSummaryText(gameId: String): String {
    val parts = paddedPlaytime(playtimeStore.millisecondsFor(gameId))
    return trf("离线可玩·已游玩{0}天{1}小时{2}分钟", parts.days, parts.hours, parts.minutes)
}

/** Called from MainActivity.onResume: update only text views, never rebuild the page. */
internal fun MainActivity.refreshMyGamesPlaytimeViews() {
    myGamesPlaytimeTotalView?.text = playtimeValueText(playtimeStore.totalMilliseconds())
    for ((id, view) in myGamesPlaytimeRowViews) {
        view.text = playtimeSummaryText(id)
    }
    applySharedCardValueSize()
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
    val rowIds = myGamesSelectionRows.keys
    val allSelected = rowIds.isNotEmpty() && rowIds.all { it in myGamesSelected }
    val mixed = myGamesSelected.isNotEmpty() && !allSelected
    val selectAll = makeSelectionCheckBox(checked = allSelected, interactive = true, mixed = mixed)
    selectAll.contentDescription = tr("全选")
    selectAll.setOnClickListener { toggleAllMyGamesSelection() }
    myGamesSelectAllView = selectAll
    val pageSide = pageSidePaddingDp()
    val barOuterMargin = 12f
    val bar = LinearLayout(this).apply {
        orientation = if (largeFont) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(maxOf(0f, pageSide - barOuterMargin)), dp(10f), dp(16f), dp(10f))
        background = rounded(Palette.CARD, 16f, Palette.DIVIDER)
    }
    val count = tv(trf("已选 {0} 项", myGamesSelected.size), 14f, Palette.TEXT, true)
    myGamesSelectionBarCountView = count
    val cancel = actionIconButton(R.drawable.ic_action_cancel, tr("取消"), ActionIconTone.NEUTRAL) {
        exitMyGamesSelection()
    }
    val uninstall = actionIconButton(R.drawable.ic_action_uninstall, tr("卸载"), ActionIconTone.DANGER) {
        confirmUninstallSelected()
    }
    if (largeFont) {
        val first = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        first.addView(selectAll, LinearLayout.LayoutParams(dp(48f), dp(48f)))
        first.addView(count, LinearLayout.LayoutParams(0, WRAP, 1f))
        bar.addView(first, LinearLayout.LayoutParams(MATCH, WRAP))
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
        bar.addView(selectAll, LinearLayout.LayoutParams(dp(48f), dp(48f)))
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
        val check = makeSelectionCheckBox(checked = selected, interactive = false)
        row.addView(
            check,
            LinearLayout.LayoutParams(dp(48f), dp(48f)).apply { rightMargin = dp(4f) }
        )
        myGamesSelectionChecks[game.id] = check
    }
    fun infoView(): LinearLayout {
        val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        info.addView(tv(game.title, 16f, Palette.TEXT, true))
        info.addView(
            tv(versionLine, 12f, Palette.TEXT2)
                .apply { setPadding(0, dp(3f), 0, 0) }
        )
        val played = tv(playtimeSummaryText(game.id), 12f, Palette.SUCCESS)
            .apply { setPadding(0, dp(3f), 0, 0) }
        myGamesPlaytimeRowViews[game.id] = played
        info.addView(played)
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
    if (selecting) {
        myGamesSelectionRows[game.id] = foreground as LinearLayout
        return foreground
    }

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
    if (myGamesSelected.isEmpty()) {
        myGamesSelecting = false
        setTab(1)
    } else {
        refreshMyGamesSelectionViews()
    }
}

internal fun MainActivity.toggleAllMyGamesSelection() {
    val ids = myGamesSelectionRows.keys.toList()
    if (ids.isEmpty()) return
    if (ids.all { it in myGamesSelected }) {
        myGamesSelected.clear()
        myGamesSelecting = false
        setTab(1)
        return
    }
    myGamesSelected.addAll(ids)
    refreshMyGamesSelectionViews()
}

/** Update the visible selection state in place: no page rebuild, no row re-inflation. */
internal fun MainActivity.refreshMyGamesSelectionViews() {
    val ids = myGamesSelectionRows.keys
    val allSelected = ids.isNotEmpty() && ids.all { it in myGamesSelected }
    val mixed = myGamesSelected.isNotEmpty() && !allSelected
    for (id in ids) {
        val row = myGamesSelectionRows[id] ?: continue
        val selected = id in myGamesSelected
        row.isSelected = selected
        row.background = rippleBackground(
            if (selected) Palette.CHIP else Palette.BG,
            14f,
            null,
            withAlpha(Palette.TEXT, 0x1F)
        )
        myGamesSelectionChecks[id]?.isChecked = selected
    }
    myGamesSelectionHeaderView?.text = trf("已选择 {0} 款", myGamesSelected.size)
    myGamesSelectionBarCountView?.text = trf("已选 {0} 项", myGamesSelected.size)
    myGamesSelectAllView?.let { check ->
        check.isChecked = allSelected
        (check as? TriStateCheckBox)?.mixed = mixed
    }
}

internal fun MainActivity.exitMyGamesSelection() {
    myGamesSelecting = false
    myGamesSelected.clear()
    setTab(1)
}

private fun MainActivity.makeSelectionCheckBox(
    checked: Boolean,
    interactive: Boolean,
    mixed: Boolean = false
): CheckBox = TriStateCheckBox(this).apply {
    isChecked = checked
    this.mixed = mixed
    isClickable = interactive
    isFocusable = interactive
    buttonTintList = ColorStateList.valueOf(Palette.PRIMARY)
    importantForAccessibility = if (interactive) {
        View.IMPORTANT_FOR_ACCESSIBILITY_YES
    } else {
        View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
}

/** A native CheckBox that can show a short horizontal bar for a partial "select all". */
private class TriStateCheckBox(context: Context) : CheckBox(context) {
    var mixed: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!mixed) return
        barPaint.color = buttonTintList?.defaultColor ?: Palette.PRIMARY
        val d = resources.displayMetrics.density
        val cx = compoundPaddingLeft / 2f
        val cy = height / 2f
        val halfW = 6f * d
        val halfH = 1.8f * d
        canvas.drawRoundRect(cx - halfW, cy - halfH, cx + halfW, cy + halfH, 2f * d, 2f * d, barPaint)
    }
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
