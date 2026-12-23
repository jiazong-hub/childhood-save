package com.childhoodsave.app.theme

import android.content.Context

/**
 * 一套完整的启动器配色。游戏画面不套用主题，只作用于启动器 UI。
 * onPrimary 用于主色按钮上的文字；navIdle 用于游戏库未选中时的浅色/暗色填充。
 */
data class ThemePalette(
    val id: String,
    val name: String,
    val isLight: Boolean,
    val background: Int,
    val card: Int,
    val primary: Int,
    val onPrimary: Int,
    val text: Int,
    val textSecondary: Int,
    val chip: Int,
    val divider: Int,
    val success: Int,
    val danger: Int,
    val dangerContainer: Int,
    val navIdle: Int
)

object Themes {

    val WARM = ThemePalette(
        id = "warm", name = "暖米白", isLight = true,
        background = 0xFFF7F4EC.toInt(),
        card = 0xFFE9DFCA.toInt(),
        primary = 0xFF665A44.toInt(),
        onPrimary = 0xFFFFFFFF.toInt(),
        text = 0xFF443B2C.toInt(),
        textSecondary = 0xFF665F50.toInt(),
        chip = 0xFFECE6D9.toInt(),
        divider = 0xFFE2DACB.toInt(),
        success = 0xFF5F7057.toInt(),
        danger = 0xFF9B473D.toInt(),
        dangerContainer = 0xFFF1DCD7.toInt(),
        navIdle = 0xFFB7AA92.toInt()
    )

    val SAGE = ThemePalette(
        id = "sage", name = "鼠尾草绿", isLight = true,
        background = 0xFFF1F4ED.toInt(),
        card = 0xFFDDE5D6.toInt(),
        primary = 0xFF5C6E55.toInt(),
        onPrimary = 0xFFFFFFFF.toInt(),
        text = 0xFF3B4337.toInt(),
        textSecondary = 0xFF5B6551.toInt(),
        chip = 0xFFE4E9DE.toInt(),
        divider = 0xFFDBE3D5.toInt(),
        success = 0xFF55654D.toInt(),
        danger = 0xFF99564D.toInt(),
        dangerContainer = 0xFFEBDAD4.toInt(),
        navIdle = 0xFFA9B39F.toInt()
    )

    val BLUE = ThemePalette(
        id = "blue", name = "雾霾蓝", isLight = true,
        background = 0xFFF1F3F5.toInt(),
        card = 0xFFDCE3E9.toInt(),
        primary = 0xFF566875.toInt(),
        onPrimary = 0xFFFFFFFF.toInt(),
        text = 0xFF38414A.toInt(),
        textSecondary = 0xFF58636C.toInt(),
        chip = 0xFFE3E9EE.toInt(),
        divider = 0xFFDCE3E9.toInt(),
        success = 0xFF54655C.toInt(),
        danger = 0xFF99544D.toInt(),
        dangerContainer = 0xFFECDAD6.toInt(),
        navIdle = 0xFFA6B0B8.toInt()
    )

    val MAUVE = ThemePalette(
        id = "mauve", name = "藕荷", isLight = true,
        background = 0xFFF4F1F2.toInt(),
        card = 0xFFE6DEE2.toInt(),
        primary = 0xFF6F5F68.toInt(),
        onPrimary = 0xFFFFFFFF.toInt(),
        text = 0xFF443C41.toInt(),
        textSecondary = 0xFF665B62.toInt(),
        chip = 0xFFECE5E9.toInt(),
        divider = 0xFFE4DBE0.toInt(),
        success = 0xFF56674F.toInt(),
        danger = 0xFF9B4F5A.toInt(),
        dangerContainer = 0xFFF0DBDF.toInt(),
        navIdle = 0xFFB9AAB3.toInt()
    )

    val GRAPHITE = ThemePalette(
        id = "graphite", name = "石墨", isLight = false,
        background = 0xFF2E3033.toInt(),
        card = 0xFF3A3D41.toInt(),
        primary = 0xFFC7A97F.toInt(),
        onPrimary = 0xFF2B241C.toInt(),
        text = 0xFFE9E5DE.toInt(),
        textSecondary = 0xFFB6A99A.toInt(),
        chip = 0xFF3F4246.toInt(),
        divider = 0xFF474A4E.toInt(),
        success = 0xFF9DB38C.toInt(),
        danger = 0xFFF0AA9E.toInt(),
        dangerContainer = 0xFF493C3A.toInt(),
        navIdle = 0xFF6F6C66.toInt()
    )

    val ALL: List<ThemePalette> = listOf(WARM, SAGE, BLUE, MAUVE, GRAPHITE)

    fun byId(id: String?): ThemePalette = ALL.firstOrNull { it.id == id } ?: WARM
}

object ThemeManager {

    private const val PREFS = "childhood_save"
    private const val KEY = "theme_id"

    var current: ThemePalette = Themes.WARM
        private set

    fun init(context: Context) {
        current = Themes.byId(prefs(context).getString(KEY, null))
    }

    fun select(context: Context, theme: ThemePalette) {
        current = theme
        prefs(context).edit().putString(KEY, theme.id).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
