package com.childhoodsave.app

import android.app.Dialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import com.childhoodsave.app.theme.ThemeManager
import com.childhoodsave.app.theme.ThemePalette
import com.childhoodsave.app.theme.Themes

private enum class DialogButtonStyle { FILLED, TONAL, TEXT }

private fun Context.dialogButton(label: String, style: DialogButtonStyle, action: () -> Unit): TextView {
    val textColor = when (style) {
        DialogButtonStyle.FILLED -> Palette.ON_PRIMARY
        DialogButtonStyle.TONAL -> Palette.TEXT
        DialogButtonStyle.TEXT -> Palette.PRIMARY
    }
    val background = when (style) {
        DialogButtonStyle.FILLED ->
            rippleBackground(Palette.PRIMARY, 12f, null, withAlpha(Palette.ON_PRIMARY, 0x40))
        DialogButtonStyle.TONAL ->
            rippleBackground(Palette.CHIP, 12f, null, withAlpha(Palette.TEXT, 0x24))
        DialogButtonStyle.TEXT ->
            rippleBackground(Color.TRANSPARENT, 12f, null, withAlpha(Palette.PRIMARY, 0x30))
    }
    return tv(label, 15f, textColor, true).apply {
        gravity = Gravity.CENTER
        minimumHeight = dp(48f)
        minimumWidth = dp(48f)
        setPadding(dp(18f), dp(12f), dp(18f), dp(12f))
        this.background = background
        isClickable = true
        setOnClickListener { action() }
        attachPressScale()
    }
}

/** 随主题变色的通用对话框，替代系统 AlertDialog（深色主题下不会突兀）。 */
fun Context.showThemedDialog(
    title: String,
    message: String,
    positive: String = tr("好"),
    negative: String? = null,
    neutral: String? = null,
    onPositive: () -> Unit = {},
    onNegative: (() -> Unit)? = null,
    onNeutral: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    compact: Boolean = false
) {
    val dialog = Dialog(this)
    val root = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22f), dp(20f), dp(22f), dp(14f))
        background = rounded(Palette.CARD, 18f)
    }
    root.addView(tv(title, 18f, Palette.TEXT, true))
    root.addView(tv(message, 14f, Palette.TEXT2).apply { setPadding(0, dp(10f), 0, 0) })

    val buttonCount = 1 + (if (neutral != null) 1 else 0) + (if (negative != null) 1 else 0)
    // 竖排：一屏一个主按钮；横屏/竖屏、大字体与三按钮对话框都使用同一顺序，
    // 主按钮（继续游戏等）在最上方并突出显示。普通两按钮在默认字体下保持横排。
    val stacked = compact || buttonCount >= 3 || resources.configuration.fontScale >= 1.3f
    val buttons = LinearLayout(this).apply {
        orientation = if (stacked) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        gravity = if (stacked) Gravity.CENTER_HORIZONTAL else Gravity.END
        setPadding(0, dp(18f), 0, 0)
    }

    fun addButton(label: String, style: DialogButtonStyle, action: () -> Unit) {
        val button = dialogButton(label, style) {
            dialog.dismiss()
            action()
        }
        val params = if (stacked) {
            LinearLayout.LayoutParams(MATCH, WRAP).apply {
                topMargin = if (buttons.childCount == 0) 0 else dp(8f)
            }
        } else {
            LinearLayout.LayoutParams(WRAP, WRAP).apply { marginStart = dp(8f) }
        }
        buttons.addView(button, params)
    }

    if (stacked) {
        addButton(positive, DialogButtonStyle.FILLED, onPositive)
        neutral?.let { addButton(it, DialogButtonStyle.TONAL) { onNeutral?.invoke() } }
        negative?.let { addButton(it, DialogButtonStyle.TONAL) { onNegative?.invoke() } }
    } else {
        neutral?.let { addButton(it, DialogButtonStyle.TEXT) { onNeutral?.invoke() } }
        negative?.let { addButton(it, DialogButtonStyle.TEXT) { onNegative?.invoke() } }
        addButton(positive, DialogButtonStyle.FILLED, onPositive)
    }
    root.addView(buttons, LinearLayout.LayoutParams(MATCH, WRAP))

    val body = if (stacked) ScrollView(this).apply {
        background = rounded(Palette.CARD, 18f)
        clipToOutline = true
        addView(root)
    } else root
    dialog.setContentView(body)
    dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    dialog.window?.setTitle(title)
    val windowWidth = (resources.displayMetrics.widthPixels * 0.86f).toInt()
    dialog.window?.setLayout(if (stacked) minOf(windowWidth, dp(360f)) else windowWidth, WRAP)
    if (stacked) dialog.window?.setGravity(Gravity.CENTER)
    dialog.setOnDismissListener { onDismiss?.invoke() }
    dialog.show()
    body.animateDialogIn()
}

/**
 * 统一样式的任务进度框（下载游戏包、启动器更新、刷新目录共用）。
 * - 标题下是阶段文字、进度条；阶段文字只在显式 announce 时触发读屏播报，避免百分比刷屏。
 * - 只有下载阶段显示「取消」；进入校验/安装后调用 disableCancel() 隐藏并停用取消入口。
 */
class TaskProgressDialog(
    context: Context,
    title: String,
    message: String,
    indeterminate: Boolean = false,
    cancelLabel: String? = null,
    onCancel: (() -> Unit)? = null
) {
    private val dialog = Dialog(context)
    private val content: LinearLayout
    private val messageView: TextView
    private val bar: ProgressBar
    private val cancelButton: TextView?

    init {
        content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(context.dp(22f), context.dp(20f), context.dp(22f), context.dp(16f))
            background = context.rounded(Palette.CARD, 18f)
        }
        content.addView(context.tv(title, 18f, Palette.TEXT, true))
        messageView = context.tv(message, 14f, Palette.TEXT2).apply {
            setPadding(0, context.dp(10f), 0, context.dp(14f))
        }
        content.addView(messageView)
        bar = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            isIndeterminate = indeterminate
            progressTintList = ColorStateList.valueOf(Palette.PRIMARY)
            indeterminateTintList = ColorStateList.valueOf(Palette.PRIMARY)
            minimumHeight = context.dp(8f)
        }
        content.addView(bar, LinearLayout.LayoutParams(MATCH, WRAP))

        cancelButton = if (cancelLabel != null && onCancel != null) {
            context.dialogButton(cancelLabel, DialogButtonStyle.TONAL) { onCancel() }.also { button ->
                button.setOnClickListener {
                    button.isEnabled = false
                    button.isClickable = false
                    button.text = tr("正在取消…")
                    onCancel()
                }
                content.addView(button, LinearLayout.LayoutParams(MATCH, WRAP).apply {
                    topMargin = context.dp(10f)
                })
            }
        } else null

        dialog.setContentView(content)
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setTitle(title)
        dialog.window?.setLayout(
            minOf((context.resources.displayMetrics.widthPixels * 0.86f).toInt(), context.dp(360f)),
            WRAP
        )
        dialog.window?.setGravity(Gravity.CENTER)
    }

    fun show() {
        if (!dialog.isShowing) {
            dialog.show()
            content.animateDialogIn()
        }
    }

    fun isShowing(): Boolean = dialog.isShowing

    /** percent 为 null 时显示不确定进度；announce 用于阶段切换的读屏播报。 */
    fun update(message: String, percent: Int? = null, announce: Boolean = false) {
        if (!dialog.isShowing) return
        messageView.text = message
        if (announce && motionEnabled()) {
            messageView.animate().cancel()
            messageView.alpha = 0.4f
            messageView.animate().alpha(1f).setDuration(160).start()
        }
        if (percent == null) {
            if (!bar.isIndeterminate) bar.isIndeterminate = true
        } else {
            if (bar.isIndeterminate) bar.isIndeterminate = false
            bar.setProgress(percent.coerceIn(0, 100), motionEnabled())
        }
        if (announce) content.announceForAccessibility(message)
    }

    /** 下载完成并开始校验/安装后，不再允许取消。 */
    fun disableCancel() {
        cancelButton?.let {
            it.isEnabled = false
            it.isClickable = false
            it.visibility = View.GONE
        }
    }

    fun dismiss() {
        if (dialog.isShowing) dialog.dismiss()
    }
}

/** 主题选择器：色块 + 名称，点选后由调用方保存并重建界面。 */
fun Context.showThemePicker(onPick: (ThemePalette) -> Unit) {
    val dialog = Dialog(this)
    val root = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20f), dp(18f), dp(20f), dp(12f))
        background = rounded(Palette.CARD, 18f)
    }
    root.addView(tv(tr("主题"), 18f, Palette.TEXT, true))
    root.addView(
        tv(tr("只改变启动器配色，游戏画面保持原版。"), 12f, Palette.TEXT2)
            .apply { setPadding(0, dp(6f), 0, dp(10f)) }
    )

    Themes.ALL.forEach { theme ->
        val selected = theme.id == ThemeManager.current.id
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(48f)
            setPadding(dp(10f), dp(10f), dp(10f), dp(10f))
            isClickable = true
            isSelected = selected
            background = if (selected) {
                rippleBackground(theme.chip, 12f, null, withAlpha(theme.primary, 0x40))
            } else {
                rippleBackground(Color.TRANSPARENT, 12f, null, withAlpha(Palette.TEXT, 0x20))
            }
            setOnClickListener {
                dialog.dismiss()
                onPick(theme)
            }
        }
        val dots = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(theme.background, theme.card, theme.primary, theme.text).forEach { color ->
            dots.addView(
                View(this).apply {
                    background = rounded(color, 7f, Palette.DIVIDER, 1f)
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                },
                LinearLayout.LayoutParams(dp(16f), dp(16f)).apply { rightMargin = dp(4f) }
            )
        }
        row.addView(dots)
        row.addView(
            tv(themeDisplayName(theme.id), 15f, Palette.TEXT, true).apply { setPadding(dp(12f), 0, 0, 0) },
            LinearLayout.LayoutParams(0, WRAP, 1f)
        )
        if (selected) row.addView(tv(tr("已选"), 12f, Palette.PRIMARY, true))
        root.addView(row, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(4f) })
    }

    dialog.setContentView(root)
    dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    dialog.window?.setTitle(tr("主题"))
    dialog.window?.setLayout(
        minOf((resources.displayMetrics.widthPixels * 0.86f).toInt(), dp(360f)),
        WRAP
    )
    dialog.show()
    root.animateDialogIn()
}

/** 语言、数据源等单选设置共用的选择器；选择后由调用方保存并重建界面。 */
private fun Context.showChoicePicker(
    title: String,
    subtitle: String,
    selected: String,
    options: List<Pair<String, String>>,
    onPick: (String) -> Unit
) {
    val dialog = Dialog(this)
    val root = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20f), dp(18f), dp(20f), dp(12f))
        background = rounded(Palette.CARD, 18f)
    }
    root.addView(tv(title, 18f, Palette.TEXT, true))
    root.addView(
        tv(subtitle, 12f, Palette.TEXT2)
            .apply { setPadding(0, dp(6f), 0, dp(10f)) }
    )
    options.forEach { (value, label) ->
        val selectedOption = value == selected
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(48f)
            setPadding(dp(10f), dp(10f), dp(10f), dp(10f))
            isClickable = true
            isSelected = selectedOption
            background = if (selectedOption) {
                rippleBackground(Palette.CHIP, 12f, null, withAlpha(Palette.PRIMARY, 0x40))
            } else {
                rippleBackground(Color.TRANSPARENT, 12f, null, withAlpha(Palette.TEXT, 0x20))
            }
            setOnClickListener {
                dialog.dismiss()
                onPick(value)
            }
        }
        row.addView(tv(label, 15f, Palette.TEXT, true), LinearLayout.LayoutParams(0, WRAP, 1f))
        if (selectedOption) row.addView(tv(tr("已选"), 12f, Palette.PRIMARY, true))
        root.addView(row, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(4f) })
    }

    dialog.setContentView(root)
    dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    dialog.window?.setTitle(title)
    dialog.window?.setLayout(
        minOf((resources.displayMetrics.widthPixels * 0.86f).toInt(), dp(360f)),
        WRAP
    )
    dialog.show()
    root.animateDialogIn()
}

/** 语言选择器：跟随系统 / 简体中文 / English。选择后由调用方保存并重建界面。 */
fun Context.showLanguagePicker(onPick: (String) -> Unit) {
    showChoicePicker(
        title = tr("语言"),
        subtitle = tr("启动器与游戏目录的显示语言"),
        selected = LanguageManager.selected(this),
        options = listOf(
            LanguageManager.SYSTEM to tr("跟随系统"),
            LanguageManager.CHINESE to "简体中文",
            LanguageManager.ENGLISH to "English"
        ),
        onPick = onPick
    )
}

/** 下载数据源选择器：自动（Gitee 优先）/ Gitee / GitHub。 */
fun Context.showDownloadSourcePicker(onPick: (DownloadSource) -> Unit) {
    showChoicePicker(
        title = tr("数据源"),
        subtitle = tr("启动器更新、游戏目录和下载使用的来源"),
        selected = DownloadSourceSettings.selected(this).key,
        options = DownloadSource.entries.map { it.key to it.label() },
        onPick = { key -> DownloadSource.fromKey(key)?.let(onPick) }
    )
}
