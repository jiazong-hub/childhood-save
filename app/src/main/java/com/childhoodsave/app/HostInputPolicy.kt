package com.childhoodsave.app

import android.content.Context
import android.view.MotionEvent
import android.webkit.WebView
import org.json.JSONObject
import kotlin.math.min

/**
 * Optional host input policy declared by a game package in manifest.hostInput.
 * The launcher implements generic capabilities only; all game-specific dimensions/insets
 * come from the package manifest. No gameId or game-specific constants live here.
 */
internal data class HostInputPolicy(
    val stagePointerClamp: StagePointerClamp? = null,
    val rightEdgeGestureExclusion: RightEdgeGestureExclusion? = null
) {
    companion object {
        fun parse(manifest: JSONObject?): HostInputPolicy? {
            val root = manifest?.optJSONObject("hostInput") ?: return null
            if (root.optInt("schemaVersion", 0) != 1) return null
            val clamp = StagePointerClamp.parse(root.optJSONObject("stagePointerClamp"))
            val edge = RightEdgeGestureExclusion.parse(root.optJSONObject("rightEdgeGestureExclusion"))
            return if (clamp == null && edge == null) null else HostInputPolicy(clamp, edge)
        }
    }
}

internal data class StagePointerClamp(
    val width: Float,
    val height: Float,
    val rightInset: Float,
    val bottomInset: Float,
    val cancelAsUp: Boolean
) {
    fun bounds(viewWidth: Int, viewHeight: Int): StageBounds {
        if (viewWidth <= 0 || viewHeight <= 0) return StageBounds(0f, 0f, 0f, 0f, width)
        val scale = min(viewWidth / width, viewHeight / height)
        val stageWidth = width * scale
        val stageHeight = height * scale
        val left = (viewWidth - stageWidth) / 2f
        val top = (viewHeight - stageHeight) / 2f
        return StageBounds(left, top, left + stageWidth, top + stageHeight, width)
    }

    companion object {
        fun parse(obj: JSONObject?): StagePointerClamp? {
            if (obj == null) return null
            if (obj.optString("fit", "contain") != "contain") return null
            val width = obj.optDouble("width", Double.NaN)
            val height = obj.optDouble("height", Double.NaN)
            val rightInset = obj.optDouble("rightInset", 0.0)
            val bottomInset = obj.optDouble("bottomInset", 0.0)
            if (!width.isFinite() || !height.isFinite() || width <= 0 || height <= 0) return null
            if (!rightInset.isFinite() || !bottomInset.isFinite() ||
                rightInset < 0 || bottomInset < 0 || rightInset >= width || bottomInset >= height
            ) return null
            return StagePointerClamp(
                width = width.toFloat(),
                height = height.toFloat(),
                rightInset = rightInset.toFloat(),
                bottomInset = bottomInset.toFloat(),
                cancelAsUp = obj.optBoolean("cancelAsUp", true)
            )
        }
    }
}

internal data class RightEdgeGestureExclusion(val widthDp: Float, val minApi: Int) {
    companion object {
        fun parse(obj: JSONObject?): RightEdgeGestureExclusion? {
            if (obj == null) return null
            val widthDp = obj.optDouble("widthDp", Double.NaN)
            val minApi = obj.optInt("minApi", 29)
            if (!widthDp.isFinite() || widthDp <= 0 || widthDp > 200) return null
            if (minApi < 29 || minApi > 100) return null
            return RightEdgeGestureExclusion(widthDp.toFloat(), minApi)
        }
    }
}

internal data class StageBounds(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val stageWidth: Float
) {
    val isValid: Boolean get() = right > left && bottom > top && stageWidth > 0f
    val scale: Float get() = (right - left) / stageWidth

    fun contains(x: Float, y: Float): Boolean =
        isValid && x >= left && x < right && y >= top && y < bottom

    fun clamp(x: Float, y: Float, rightInset: Float, bottomInset: Float): StagePoint {
        require(isValid) { "Stage bounds are not initialized" }
        val maxX = maxOf(left, right - rightInset * scale)
        val maxY = maxOf(top, bottom - bottomInset * scale)
        return StagePoint(x.coerceIn(left, maxX), y.coerceIn(top, maxY))
    }
}

internal data class StagePoint(val x: Float, val y: Float)

/**
 * Generic single-pointer clamp for a fitted game stage. It deliberately leaves the
 * ACTION_DOWN hit-test untouched, clamps MOVE/UP inside a manifest-defined inset box,
 * and can turn a system ACTION_CANCEL into ACTION_UP for engines that only handle release.
 */
internal class StageBoundedWebView(
    context: Context,
    private val config: StagePointerClamp
) : WebView(context) {
    private var dragWithinStage = false

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        val bounds = config.bounds(width, height)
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
                val point = bounds.clamp(event.x, event.y, config.rightInset, config.bottomInset)
                val adjusted = MotionEvent.obtain(event).apply {
                    if (actionMasked == MotionEvent.ACTION_CANCEL && config.cancelAsUp) {
                        action = MotionEvent.ACTION_UP
                    }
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
