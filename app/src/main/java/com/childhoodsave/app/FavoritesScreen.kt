package com.childhoodsave.app

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

private const val FAVORITES_TITLE_MIN_HEIGHT_SP = 29f
private const val FAVORITES_NOTE_MIN_HEIGHT_SP = 35f
private const val FAVORITES_EMPTY_TITLE_MIN_HEIGHT_SP = 24f
private const val FAVORITES_EMPTY_NOTE_MIN_HEIGHT_SP = 37f

internal fun MainActivity.favoritesView(): View {
    val (scroll, col) = page()
    addHeader(col, tr("收藏"), tr("把喜欢的游戏留在这里"))

    val favorites = favoriteIds().mapNotNull { id -> catalog.firstOrNull { it.id == id } }
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18f), dp(16f), dp(18f), dp(16f))
        background = rounded(Palette.CARD, 16f)
    }
    card.addView(
        tv(trf("已收藏 {0} 款游戏", favorites.size), 20f, Palette.TEXT, true).apply {
            setMinHeight(
                android.util.TypedValue.applyDimension(
                    android.util.TypedValue.COMPLEX_UNIT_SP,
                    FAVORITES_TITLE_MIN_HEIGHT_SP,
                    resources.displayMetrics
                ).toInt()
            )
        }
    )
    card.addView(
        tv(tr("收藏不等于安装，卸载后仍可保留。"), 12.5f, Palette.TEXT2)
            .apply {
                setPadding(0, dp(6f), 0, 0)
                setMinHeight(
                    android.util.TypedValue.applyDimension(
                        android.util.TypedValue.COMPLEX_UNIT_SP,
                        FAVORITES_NOTE_MIN_HEIGHT_SP,
                        resources.displayMetrics
                    ).toInt()
                )
            }
    )
    add(col, card, 0f, 8f)

    if (favorites.isEmpty()) {
        add(
            col,
            emptyBlock(
                tr("还没有收藏"),
                tr("在游戏详情页点按心形按钮收藏"),
                FAVORITES_EMPTY_TITLE_MIN_HEIGHT_SP,
                FAVORITES_EMPTY_NOTE_MIN_HEIGHT_SP
            ),
            18f, 0f
        )
    }
    for (game in favorites) {
        add(col, gameRow(game), 4f, 0f)
        addDivider(col)
    }
    return scroll
}
