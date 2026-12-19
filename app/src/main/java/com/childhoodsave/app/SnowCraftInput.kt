package com.childhoodsave.app

import android.content.Context
import android.view.MotionEvent
import android.webkit.WebView

/**
 * SnowCraft 固定为 592×320 的 Flash 舞台，host.html 用 scale:"showAll" 居中留黑边。
 * 以下边界只用于 SnowCraft，其它游戏（包括其它 Flash 游戏）不得使用。
 */
internal data class SnowCraftStageBounds(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val isValid: Boolean get() = right > left && bottom > top
    val scale: Float get() = (right - left) / 592f

    fun contains(x: Float, y: Float): Boolean =
        isValid && x >= left && x < right && y >= top && y < bottom

    fun clamp(x: Float, y: Float): SnowCraftStagePoint {
        require(isValid) { "SnowCraft stage bounds are not initialized" }
        // 红队角色半宽约 10 个舞台像素；右侧留 12 像素安全边距，避免角色被舞台裁掉半个身子。
        val maxX = maxOf(left, right - 12f * scale)
        val maxY = maxOf(top, bottom - 1f)
        return SnowCraftStagePoint(x.coerceIn(left, maxX), y.coerceIn(top, maxY))
    }
}

internal data class SnowCraftStagePoint(val x: Float, val y: Float)

internal fun snowCraftStageBounds(viewWidth: Int, viewHeight: Int): SnowCraftStageBounds {
    if (viewWidth <= 0 || viewHeight <= 0) return SnowCraftStageBounds(0f, 0f, 0f, 0f)
    val scale = minOf(viewWidth / 592f, viewHeight / 320f)
    val stageWidth = 592f * scale
    val stageHeight = 320f * scale
    val left = (viewWidth - stageWidth) / 2f
    val top = (viewHeight - stageHeight) / 2f
    return SnowCraftStageBounds(left, top, left + stageWidth, top + stageHeight)
}

/**
 * 仅 SnowCraft 使用的 WebView：舞台外的指针事件没有游戏内的松手命中目标，
 * 其 ActionScript 又只注册了 onRelease，因此会把红队角色永久留在“拖动中”。
 *
 * - 不改变 ACTION_DOWN 在舞台外的正常行为；
 * - 拖动从舞台内开始后，把 MOVE/UP 坐标夹回舞台，角色不会越出 0..592；
 * - 系统手势导致 ACTION_CANCEL 时，改为在最后有效坐标补一个 ACTION_UP，
 *   让 Ruffle 交付 mouseUp、SnowCraft 的 onRelease 能复位拖动状态。
 */
internal class SnowCraftWebView(context: Context) : WebView(context) {
    private var dragWithinStage = false

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        val bounds = snowCraftStageBounds(width, height)
        if (!bounds.isValid || event.pointerCount != 1) return super.dispatchTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                dragWithinStage = bounds.contains(event.x, event.y)
                return super.dispatchTouchEvent(event)
            }

            MotionEvent.ACTION_MOVE,
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                if (!dragWithinStage) return super.dispatchTouchEvent(event)
                val point = bounds.clamp(event.x, event.y)
                val adjusted = MotionEvent.obtain(event).apply {
                    if (actionMasked == MotionEvent.ACTION_CANCEL) action = MotionEvent.ACTION_UP
                    setLocation(point.x, point.y)
                }
                try {
                    return super.dispatchTouchEvent(adjusted)
                } finally {
                    if (event.actionMasked == MotionEvent.ACTION_UP ||
                        event.actionMasked == MotionEvent.ACTION_CANCEL
                    ) {
                        dragWithinStage = false
                    }
                    adjusted.recycle()
                }
            }

            else -> return super.dispatchTouchEvent(event)
        }
    }
}
