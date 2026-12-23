package com.childhoodsave.app

import android.annotation.SuppressLint
import android.animation.ValueAnimator
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import android.widget.ImageView

/** 统一的缓动曲线：进入快起慢停，退出稍快。时长控制在 90–240ms。 */
private val EASE_OUT = PathInterpolator(0.2f, 0f, 0f, 1f)
private val EASE_IN = PathInterpolator(0.4f, 0f, 1f, 1f)

/** 系统「移除动画」/动画缩放为 0 时返回 false，所有动效直接跳过。 */
fun motionEnabled(): Boolean = ValueAnimator.areAnimatorsEnabled()

/** 详情 / 关于 / 法律页：淡入 + 轻微水平位移。 */
fun View.animatePageIn(forward: Boolean = true) {
    if (!motionEnabled()) return
    animate().cancel()
    alpha = 0f
    translationX = (if (forward) 22f else -16f) * resources.displayMetrics.density
    animate().alpha(1f).translationX(0f).setDuration(220).setInterpolator(EASE_OUT).start()
}

/**
 * 底栏/手势切换：无方向时沿旧版轻微上移；横向切换时新页从手指方向滑入。
 * direction: -1 = previous page enters from the left, +1 = next page enters from the right.
 */
fun View.animateTabIn(direction: Int = 0) {
    if (!motionEnabled()) return
    animate().cancel()
    alpha = 0f
    if (direction == 0) {
        translationY = 6f * resources.displayMetrics.density
        animate().alpha(1f).translationY(0f).setDuration(190).setInterpolator(EASE_OUT).start()
    } else {
        translationX = direction * 28f * resources.displayMetrics.density
        animate().alpha(1f).translationX(0f).setDuration(220).setInterpolator(EASE_OUT).start()
    }
}

/** 弹窗 / 进度框进入：淡入 + 0.98→1 的轻微放大 + 上浮。 */
fun View.animateDialogIn() {
    if (!motionEnabled()) return
    animate().cancel()
    alpha = 0f
    scaleX = 0.98f
    scaleY = 0.98f
    translationY = 6f * resources.displayMetrics.density
    animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
        .setDuration(180).setInterpolator(EASE_OUT).start()
}

/** 收藏心形：1 → 1.16 → 1 的轻弹。 */
fun View.animateFavoritePop() {
    if (!motionEnabled()) return
    animate().cancel()
    scaleX = 1f
    scaleY = 1f
    animate().scaleX(1.16f).scaleY(1.16f).setDuration(100).setInterpolator(EASE_OUT)
        .withEndAction {
            animate().scaleX(1f).scaleY(1f).setDuration(150).setInterpolator(EASE_OUT).start()
        }.start()
}

/** 封面从占位图淡入。 */
fun ImageView.fadeInImage() {
    if (!motionEnabled()) {
        alpha = 1f
        return
    }
    animate().cancel()
    alpha = 0f
    animate().alpha(1f).setDuration(180).setInterpolator(EASE_OUT).start()
}

/** 列表首次入场：前几行错开淡入上移（最多错开 maxStaggered 项，避免长列表拖沓）。 */
fun ViewGroup.animateChildrenStagger(
    maxStaggered: Int = 5,
    stepMs: Long = 26,
    duration: Long = 200
) {
    if (!motionEnabled()) return
    val density = resources.displayMetrics.density
    for (i in 0 until childCount) {
        val child = getChildAt(i)
        child.animate().cancel()
        child.alpha = 0f
        child.translationY = 8f * density
        child.animate().alpha(1f).translationY(0f)
            .setStartDelay(minOf(i, maxStaggered) * stepMs)
            .setDuration(duration)
            .setInterpolator(EASE_OUT)
            .start()
    }
}

/** 主操作按钮 / 图标按钮按下时轻微收缩，松手或取消即恢复。 */
@SuppressLint("ClickableViewAccessibility")
fun View.attachPressScale() {
    setOnTouchListener { v, event ->
        if (motionEnabled()) {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate().cancel()
                    v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80)
                        .setInterpolator(EASE_OUT).start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.animate().cancel()
                    v.animate().scaleX(1f).scaleY(1f).setDuration(130)
                        .setInterpolator(EASE_OUT).start()
                }
            }
        }
        false
    }
}
