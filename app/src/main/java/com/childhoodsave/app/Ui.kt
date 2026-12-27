package com.childhoodsave.app

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.childhoodsave.app.theme.ThemeManager
import java.io.File

/**
 * 全局配色入口：所有界面只从这里取色，切换主题时由 ThemeManager 统一替换。
 */
object Palette {
    private val t get() = ThemeManager.current

    val BG: Int get() = t.background
    val CARD: Int get() = t.card
    val PRIMARY: Int get() = t.primary
    val ON_PRIMARY: Int get() = t.onPrimary
    val TEXT: Int get() = t.text
    val TEXT2: Int get() = t.textSecondary
    val DIVIDER: Int get() = t.divider
    val CHIP: Int get() = t.chip
    val SUCCESS: Int get() = t.success
    val DANGER: Int get() = t.danger
    val DANGER_CONTAINER: Int get() = t.dangerContainer
    val NAV_IDLE: Int get() = t.navIdle
}

fun Context.dp(v: Float): Int = TypedValue.applyDimension(
    TypedValue.COMPLEX_UNIT_DIP, v, resources.displayMetrics
).toInt()

fun Context.rounded(
    color: Int,
    radiusDp: Float,
    strokeColor: Int? = null,
    strokeWidthDp: Float = 1.2f
): GradientDrawable {
    val d = GradientDrawable()
    d.shape = GradientDrawable.RECTANGLE
    d.cornerRadius = dp(radiusDp).toFloat()
    d.setColor(color)
    if (strokeColor != null) d.setStroke(dp(strokeWidthDp).coerceAtLeast(1), strokeColor)
    return d
}

/** 把 alpha（0..255）叠到已有颜色上，用于按压高亮而不改变主题色。 */
fun withAlpha(color: Int, alpha: Int): Int =
    (color and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)

/** 圆角按压水波纹背景；fill 可透明，仍保留圆角轮廓与点按反馈。 */
fun Context.rippleBackground(
    fill: Int,
    radiusDp: Float,
    stroke: Int? = null,
    rippleColor: Int = withAlpha(Palette.TEXT, 0x24)
): RippleDrawable = RippleDrawable(
    ColorStateList.valueOf(rippleColor),
    rounded(fill, radiusDp, stroke),
    // 透明填充的按钮需要显式遮罩，否则部分系统版本会把水波纹裁剪成空轮廓。
    rounded(Color.WHITE, radiusDp)
)

fun Context.tv(text: CharSequence, sp: Float, color: Int = Palette.TEXT, bold: Boolean = false): TextView =
    TextView(this).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        setTextColor(color)
        if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        includeFontPadding = false
    }

fun Context.space(h: Float): View = View(this).apply {
    layoutParams = LinearLayout.LayoutParams(1, dp(h))
}

fun Context.divider(): View = View(this).apply { setBackgroundColor(Palette.DIVIDER) }

fun Context.actionButton(label: String, filled: Boolean = true, onClick: () -> Unit): TextView {
    val t = tv(label, 15f, if (filled) Palette.ON_PRIMARY else Palette.PRIMARY, true)
    t.gravity = Gravity.CENTER
    t.setPadding(dp(18f), dp(12f), dp(18f), dp(12f))
    t.minimumHeight = dp(48f)
    t.minimumWidth = dp(48f)
    t.background = if (filled) {
        rippleBackground(Palette.PRIMARY, 12f, null, withAlpha(Palette.ON_PRIMARY, 0x40))
    } else {
        rippleBackground(Color.TRANSPARENT, 12f, Palette.PRIMARY, withAlpha(Palette.PRIMARY, 0x30))
    }
    t.isClickable = true
    t.setOnClickListener { onClick() }
    t.attachPressScale()
    return t
}

/** Visual role of an icon-only action; every colour comes from the active ThemePalette. */
internal enum class ActionIconTone { PRIMARY, SECONDARY, DANGER, NEUTRAL }

/**
 * Compact icon action used in game rows, game details and the selection bar.
 * The visual pill is 40dp (or the requested size) inside a full 48dp touch target.
 */
internal fun Context.actionIconButton(
    iconRes: Int,
    description: String,
    tone: ActionIconTone,
    visualDp: Int = 40,
    iconDp: Float = 22f,
    touchDp: Int = 48,
    onClick: () -> Unit
): View {
    val fill = when (tone) {
        ActionIconTone.PRIMARY -> Palette.PRIMARY
        ActionIconTone.SECONDARY -> Palette.CHIP
        ActionIconTone.DANGER -> Palette.DANGER_CONTAINER
        ActionIconTone.NEUTRAL -> Palette.CHIP
    }
    val tint = when (tone) {
        ActionIconTone.PRIMARY -> Palette.ON_PRIMARY
        ActionIconTone.SECONDARY -> Palette.PRIMARY
        ActionIconTone.DANGER -> Palette.DANGER
        ActionIconTone.NEUTRAL -> Palette.TEXT2
    }
    val stroke = when (tone) {
        ActionIconTone.PRIMARY -> null
        ActionIconTone.SECONDARY -> withAlpha(Palette.PRIMARY, 0xA0)
        ActionIconTone.DANGER -> withAlpha(Palette.DANGER, 0x78)
        ActionIconTone.NEUTRAL -> withAlpha(Palette.TEXT2, 0x78)
    }
    val button = FrameLayout(this).apply {
        contentDescription = description
        isClickable = true
        isFocusable = true
        background = rippleBackground(fill, 12f, stroke, withAlpha(tint, 0x40))
        setOnClickListener { onClick() }
        attachPressScale()
    }
    button.addView(
        ImageView(this).apply {
            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(tint)
            scaleType = ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        },
        FrameLayout.LayoutParams(dp(iconDp), dp(iconDp), Gravity.CENTER)
    )
    return FrameLayout(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(touchDp.toFloat()), dp(touchDp.toFloat()))
        tag = PAGE_SWIPE_OPT_OUT
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        addView(button, FrameLayout.LayoutParams(dp(visualDp.toFloat()), dp(visualDp.toFloat()), Gravity.CENTER))
        addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
            view.touchDelegate = android.view.TouchDelegate(
                android.graphics.Rect(0, 0, view.width, view.height), button
            )
        }
    }
}

/**
 * Large icon action for the game-details action row.
 *
 * It deliberately uses the whole button as its hit target instead of the compact
 * [actionIconButton]'s small square inside an invisible wrapper, so replacing the
 * old text label with an icon does not shrink the action's visual footprint.
 */
internal fun Context.wideActionIconButton(
    iconRes: Int,
    description: String,
    tone: ActionIconTone,
    widthDp: Int? = null,
    heightDp: Int = DETAIL_ACTION_HEIGHT_DP.toInt(),
    iconDp: Float = 25f,
    onClick: () -> Unit
): View {
    val fill = when (tone) {
        ActionIconTone.PRIMARY -> Palette.PRIMARY
        ActionIconTone.SECONDARY -> Palette.CHIP
        ActionIconTone.DANGER -> Palette.DANGER_CONTAINER
        ActionIconTone.NEUTRAL -> Palette.CHIP
    }
    val tint = when (tone) {
        ActionIconTone.PRIMARY -> Palette.ON_PRIMARY
        ActionIconTone.SECONDARY -> Palette.PRIMARY
        ActionIconTone.DANGER -> Palette.DANGER
        ActionIconTone.NEUTRAL -> Palette.TEXT2
    }
    val stroke = when (tone) {
        ActionIconTone.PRIMARY -> null
        ActionIconTone.SECONDARY -> withAlpha(Palette.PRIMARY, 0xA0)
        ActionIconTone.DANGER -> withAlpha(Palette.DANGER, 0x78)
        ActionIconTone.NEUTRAL -> withAlpha(Palette.TEXT2, 0x78)
    }
    return FrameLayout(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            if (widthDp == null) MATCH else dp(widthDp.toFloat()),
            dp(heightDp.toFloat())
        )
        contentDescription = description
        isClickable = true
        isFocusable = true
        tag = PAGE_SWIPE_OPT_OUT
        background = rippleBackground(fill, 12f, stroke, withAlpha(tint, 0x40))
        setOnClickListener { onClick() }
        attachPressScale()
        addView(
            ImageView(context).apply {
                setImageResource(iconRes)
                imageTintList = ColorStateList.valueOf(tint)
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            },
            FrameLayout.LayoutParams(dp(iconDp), dp(iconDp), Gravity.CENTER)
        )
    }
}

/** 图标按钮：48dp 触控面积 + 读屏名称 + 点按水波纹。 */
fun Context.iconButton(glyph: String, description: String, onClick: () -> Unit): TextView =
    tv(glyph, 24f, Palette.TEXT).apply {
        gravity = Gravity.CENTER
        contentDescription = description
        minimumWidth = dp(48f)
        minimumHeight = dp(48f)
        setPadding(0, 0, 0, 0)
        background = rippleBackground(Color.TRANSPARENT, 24f, null, withAlpha(Palette.TEXT, 0x30))
        isClickable = true
        setOnClickListener { onClick() }
        attachPressScale()
    }

/**
 * 返回按钮：矢量箭头 + 可见的圆形 tonal 背景 + 48dp 触控面积 + 水波纹 + 按压缩放。
 * 不使用「←」字符，避免看起来像普通文字。
 */
fun Context.backButton(onClick: () -> Unit): View {
    val container = FrameLayout(this).apply {
        minimumWidth = dp(48f)
        minimumHeight = dp(48f)
        contentDescription = tr("返回")
        isClickable = true
        background = rippleBackground(Palette.CHIP, 24f, null, withAlpha(Palette.TEXT, 0x30))
        setOnClickListener { onClick() }
        attachPressScale()
    }
    val icon = ImageView(this).apply {
        setImageResource(R.drawable.ic_back)
        imageTintList = ColorStateList.valueOf(Palette.TEXT)
        scaleType = ImageView.ScaleType.CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    container.addView(
        icon,
        FrameLayout.LayoutParams(dp(24f), dp(24f), Gravity.CENTER)
    )
    return container
}

/** 小圆角标签（分类 chip / 状态标签） */
fun Context.chip(label: String, selected: Boolean): TextView {
    val t = tv(label, 13f, if (selected) Palette.ON_PRIMARY else Palette.TEXT2, selected)
    t.gravity = Gravity.CENTER
    t.setPadding(dp(14f), dp(7f), dp(14f), dp(7f))
    t.minimumHeight = dp(36f)
    t.isSelected = selected
    t.background = if (selected) {
        rippleBackground(Palette.PRIMARY, 20f, null, withAlpha(Palette.ON_PRIMARY, 0x40))
    } else {
        rippleBackground(Palette.CHIP, 20f, null, withAlpha(Palette.TEXT, 0x24))
    }
    return t
}

val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "—"
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    return if (kb < 1024) String.format("%.1f KB", kb) else String.format("%.1f MB", kb / 1024)
}

/** 存储用量等“为 0 也应显示数值”的场景，显示 0 B 而不是占位破折号。 */
fun formatSizeOrZero(bytes: Long): String = if (bytes <= 0) "0 B" else formatSize(bytes)

fun File.treeSize(): Long =
    if (isDirectory) walkTopDown().filter { it.isFile }.sumOf { it.length() } else 0L

/** 空状态块：标题 + 说明（可选最小行高用于跨语言对齐） */
fun Context.emptyBlock(
    title: String,
    sub: String,
    titleMinHeightSp: Float? = null,
    subMinHeightSp: Float? = null
): View {
    val v = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(dp(16f), dp(36f), dp(16f), dp(36f))
    }
    val titleView = tv(title, 16f, Palette.TEXT, true).apply {
        gravity = Gravity.CENTER
        titleMinHeightSp?.let {
            setMinHeight(
                android.util.TypedValue.applyDimension(
                    android.util.TypedValue.COMPLEX_UNIT_SP, it, resources.displayMetrics
                ).toInt()
            )
        }
    }
    val subView = tv(sub, 12.5f, Palette.TEXT2).apply {
        gravity = Gravity.CENTER
        setPadding(0, dp(8f), 0, 0)
        subMinHeightSp?.let {
            setMinHeight(
                android.util.TypedValue.applyDimension(
                    android.util.TypedValue.COMPLEX_UNIT_SP, it, resources.displayMetrics
                ).toInt()
            )
        }
    }
    v.addView(titleView)
    v.addView(subView)
    return v
}

internal fun MainActivity.gameCoverView(
    game: GameInfo,
    radiusDp: Float,
    fitAspect: Boolean = false
): View {
    val container = android.widget.FrameLayout(this).apply {
        background = rounded(Palette.CARD, radiusDp)
        clipToOutline = true
    }
    val image = ImageView(this).apply {
        scaleType = if (fitAspect) ImageView.ScaleType.FIT_CENTER else ImageView.ScaleType.CENTER_CROP
    }
    val placeholder = tv(game.title.take(1), 20f, Palette.TEXT2, true).apply {
        gravity = Gravity.CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    container.addView(placeholder, android.widget.FrameLayout.LayoutParams(MATCH, MATCH))
    container.addView(image, android.widget.FrameLayout.LayoutParams(MATCH, MATCH))
    val local = game.cover.takeIf { it.isNotBlank() }?.let { path ->
        val root = installer.gameDir(game.id).canonicalFile
        val file = File(root, path).canonicalFile
        file.takeIf { it.path.startsWith(root.path + File.separator) }
    }
    val remote = game.directoryCover?.file
    if (local != null || remote != null) {
        GameCovers.load(this, local, remote) { bitmap ->
            runOnUiThread {
                if (container.parent != null && !isDestroyed) {
                    image.setImageBitmap(bitmap)
                    if (fitAspect && bitmap.width > 0 && bitmap.height > 0) {
                        // The rounded container itself adopts the image's aspect ratio.
                        // If height would exceed the limit, shrink the container's WIDTH
                        // (and centre it); never keep a fixed width with blank side bars.
                        container.post {
                            val size = detailCoverDisplaySize(
                                availableWidth = container.width,
                                imageWidth = bitmap.width,
                                imageHeight = bitmap.height,
                                maxHeight = dp(280f)
                            )
                            val params = container.layoutParams
                            if (size.width > 0 && params != null) {
                                params.width = size.width
                                params.height = size.height
                                if (params is LinearLayout.LayoutParams) {
                                    params.gravity = Gravity.CENTER_HORIZONTAL
                                }
                                container.layoutParams = params
                            }
                        }
                    }
                    image.fadeInImage()
                }
            }
        }
    }
    return container
}

/** 设置/详情通用行：标题 + [绿色圆点] + 值 + ›，底部带分割线；onClick 为空时不可点击且无箭头。 */
fun Context.infoRow(
    title: String,
    value: String,
    showUpdateDot: Boolean = false,
    minHeightDp: Float = 48f,
    onClick: (() -> Unit)? = null
): View {
    val stacked = resources.configuration.fontScale >= 1.5f
    val clickable = onClick != null
    val row = LinearLayout(this).apply {
        orientation = if (stacked) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        if (!stacked) gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(14f), 0, dp(14f))
        minimumHeight = dp(minHeightDp)
        if (clickable) {
            background = rippleBackground(Color.TRANSPARENT, 12f, null, withAlpha(Palette.TEXT, 0x1F))
            isClickable = true
            setOnClickListener { onClick?.invoke() }
        }
    }
    fun updateDot(): View = View(this).apply {
        background = rounded(Palette.SUCCESS, 4f)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    if (stacked) {
        // 大字体下英文标签与值并排会把标题挤成逐字换行；标题/圆点与值改为上下两行。
        val titleLine = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleLine.addView(tv(title, 16f, Palette.TEXT, true))
        if (showUpdateDot) {
            titleLine.addView(
                updateDot(),
                LinearLayout.LayoutParams(dp(8f), dp(8f)).apply { marginStart = dp(8f) }
            )
        }
        titleLine.addView(View(this), LinearLayout.LayoutParams(0, dp(1f), 1f))
        if (clickable) titleLine.addView(tv("  ›", 16f, Palette.TEXT2))
        row.addView(titleLine, LinearLayout.LayoutParams(MATCH, WRAP))
        row.addView(
            tv(value, 13f, Palette.TEXT2).apply { setPadding(0, dp(4f), 0, 0) },
            LinearLayout.LayoutParams(MATCH, WRAP)
        )
    } else {
        row.addView(tv(title, 16f, Palette.TEXT, true), LinearLayout.LayoutParams(0, WRAP, 1f))
        if (showUpdateDot) {
            row.addView(
                updateDot(),
                LinearLayout.LayoutParams(dp(8f), dp(8f)).apply { rightMargin = dp(6f) }
            )
        }
        row.addView(tv(value, 13f, Palette.TEXT2))
        if (clickable) row.addView(tv("  ›", 16f, Palette.TEXT2))
    }
    val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    wrap.addView(row, LinearLayout.LayoutParams(MATCH, WRAP))
    wrap.addView(divider(), LinearLayout.LayoutParams(MATCH, dp(1f)))
    return wrap
}
