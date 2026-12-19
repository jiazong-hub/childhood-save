package com.childhoodsave.app

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.text.Editable
import android.text.TextWatcher

internal fun MainActivity.libraryView(): View {
    val (scroll, col) = page()
    addHeader(col, "童年存档", "童年已存档，快乐可继续。")
    col.isFocusableInTouchMode = true
    val search = EditText(this).apply {
        isSingleLine = true
        hint = "搜索游戏"
        setText(libraryQuery)
        setTextColor(Palette.TEXT)
        setHintTextColor(Palette.TEXT2)
        textSize = 16f
        minimumHeight = dp(48f)
        setPadding(dp(14f), 0, dp(14f), 0)
        background = rounded(Palette.CARD, 14f, Palette.DIVIDER, 1f)
    }
    val searchRow = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(search, LinearLayout.LayoutParams(0, WRAP, 1f))
        if (OnlineCatalog.configured) {
            val refresh = actionButton("刷新目录", filled = false) { refreshCatalog() }
            addView(refresh, LinearLayout.LayoutParams(WRAP, WRAP).apply { marginStart = dp(10f) })
        }
    }
    add(col, searchRow, 0f, 14f)

    val filters = LinearLayout(this)
    val filterScroll = HorizontalScrollView(this).apply {
        isHorizontalScrollBarEnabled = false
        addView(filters)
    }
    add(col, filterScroll, 0f, 10f)

    val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    add(col, results)
    fun renderResults() {
        results.removeAllViews()
        val query = libraryQuery.trim()
        val matches = catalog.filter { game ->
            (libraryPlatform.isEmpty() || game.platform == libraryPlatform) &&
                listOf(game.title, game.subtitle, game.author).any { it.contains(query, ignoreCase = true) }
        }
        if (matches.isEmpty()) add(results, emptyBlock("没有匹配的游戏", "试试其他关键词或平台"), 20f, 0f)
        for (game in matches) {
            add(results, gameRow(game), 4f, 0f)
            addDivider(results)
        }
    }

    val platforms = listOf("") + catalog.map { it.platform }.filter { it.isNotBlank() }.distinct()
    if (libraryPlatform !in platforms) libraryPlatform = ""
    fun renderFilters() {
        filters.removeAllViews()
        for (platform in platforms) {
            val filter = chip(platform.ifEmpty { "全部" }, platform == libraryPlatform)
            filter.minimumHeight = dp(48f)
            filter.setOnClickListener {
                libraryPlatform = platform
                renderFilters()
                renderResults()
            }
            filters.addView(filter, LinearLayout.LayoutParams(WRAP, WRAP).apply { marginEnd = dp(8f) })
        }
    }
    search.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(text: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) = Unit
        override fun afterTextChanged(text: Editable?) {
            libraryQuery = text?.toString().orEmpty()
            renderResults()
        }
    })
    renderFilters()
    renderResults()
    results.post { results.animateChildrenStagger() }
    return scroll
}

internal fun MainActivity.gameRow(game: GameInfo): View {
    val installed = installer.isInstalled(game.id)
    val actionLabel = gameActionLabel(installed, game.download != null, game.builtin)
    fun onAction() {
        if (installer.isInstalled(game.id)) launchGame(game.id) else install(game)
    }
    fun infoView(): LinearLayout {
        val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        info.addView(tv(game.title, 17f, Palette.TEXT, true))
        info.addView(tv(metaLine(game), 12.5f, Palette.TEXT2).apply { setPadding(0, dp(3f), 0, 0) })
        info.addView(
            tv(
                if (installed) "已安装 · 离线可玩" else "未安装",
                12f,
                if (installed) Palette.SUCCESS else Palette.TEXT2
            ).apply { setPadding(0, dp(3f), 0, 0) }
        )
        return info
    }

    // 大字体：把操作按钮移到信息下方，给标题和元信息留出整行宽度，避免断词与挤压。
    if (resources.configuration.fontScale >= 1.5f) {
        val stacked = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10f), 0, dp(10f))
            isClickable = true
            setOnClickListener { showDetail(game) }
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(gameCoverView(game, 12f), LinearLayout.LayoutParams(dp(64f), dp(64f)))
        top.addView(
            infoView(),
            LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(12f) }
        )
        stacked.addView(top, LinearLayout.LayoutParams(MATCH, WRAP))
        stacked.addView(
            actionButton(actionLabel) { onAction() },
            LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(10f) }
        )
        return stacked
    }

    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(10f), 0, dp(10f))
        isClickable = true
        setOnClickListener { showDetail(game) }
    }
    row.addView(gameCoverView(game, 12f), LinearLayout.LayoutParams(dp(72f), dp(72f)))
    val lp = LinearLayout.LayoutParams(0, WRAP, 1f)
    lp.leftMargin = dp(12f)
    lp.rightMargin = dp(10f)
    row.addView(infoView(), lp)

    row.addView(actionButton(actionLabel) { onAction() })
    return row
}

internal fun MainActivity.metaLine(game: GameInfo): String {
    val parts = ArrayList<String>()
    if (game.subtitle.isNotBlank()) parts.add(game.subtitle)
    if (game.platform.isNotBlank()) parts.add(game.platform)
    if (game.year > 0) parts.add(game.year.toString())
    return parts.joinToString(" · ")
}
