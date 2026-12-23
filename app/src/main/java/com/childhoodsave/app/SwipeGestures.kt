package com.childhoodsave.app

import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import android.widget.HorizontalScrollView

/** Marks an expanded-touch-target wrapper so the whole 48dp hit area is excluded from page swipes. */
internal val PAGE_SWIPE_OPT_OUT = Any()

private val SWIPE_EASE = PathInterpolator(0.2f, 0f, 0f, 1f)

/**
 * One horizontal gesture has one owner:
 * - a touch that starts in an installed row stays with [SwipeRevealRow];
 * - a touch that starts in blank space may be claimed by [SwipeTabHost];
 * - controls mark themselves clickable (or tagged) and never start a page swipe.
 */
@SuppressLint("ClickableViewAccessibility", "ViewConstructor")
internal class SwipeRevealRow(
    context: Context,
    private val foreground: View,
    private val actionLayer: View,
    private val actionWidthPx: Int
) : FrameLayout(context) {
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    private var startTranslation = 0f
    private var dragging = false
    private var velocity: VelocityTracker? = null
    var isOpen = false
        private set
    var onWillInteract: ((SwipeRevealRow) -> Unit)? = null
    var onOpened: ((SwipeRevealRow) -> Unit)? = null
    var onClosed: ((SwipeRevealRow) -> Unit)? = null

    init {
        clipChildren = true
        addView(actionLayer, LayoutParams(actionWidthPx, MATCH, Gravity.END))
        addView(foreground, LayoutParams(MATCH, WRAP))
        actionLayer.visibility = INVISIBLE
        actionLayer.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                onWillInteract?.invoke(this)
                downX = ev.x
                downY = ev.y
                startTranslation = foreground.translationX
                dragging = false
                velocity?.recycle()
                velocity = VelocityTracker.obtain().also { it.addMovement(ev) }
                // While open, a tap on the foreground closes it rather than opening the game.
                if (isOpen && ev.x < width - actionWidthPx) return true
            }
            MotionEvent.ACTION_MOVE -> {
                velocity?.addMovement(ev)
                val dx = ev.x - downX
                val dy = ev.y - downY
                if (!dragging && kotlin.math.abs(dx) > slop && kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.15f) {
                    dragging = true
                    actionLayer.visibility = VISIBLE
                    parent?.requestDisallowInterceptTouchEvent(true)
                    return true
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> recycleVelocity()
        }
        return dragging
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        velocity?.addMovement(ev)
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (!isOpen) startTranslation = foreground.translationX
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.x - downX
                if (!dragging && kotlin.math.abs(dx) > slop) dragging = true
                if (dragging) {
                    actionLayer.visibility = VISIBLE
                    foreground.animate().cancel()
                    foreground.translationX = (startTranslation + dx).coerceIn(-actionWidthPx.toFloat(), 0f)
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                val dx = ev.x - downX
                velocity?.let {
                    it.computeCurrentVelocity(1000)
                    val vx = it.xVelocity
                    val fling = kotlin.math.abs(vx) > ViewConfiguration.get(context).scaledMinimumFlingVelocity * 2
                    val shouldOpen = if (dragging) {
                        (fling && vx < 0) || (!fling && -foreground.translationX > actionWidthPx * 0.45f)
                    } else false
                    settle(shouldOpen)
                } ?: settle(false)
                recycleVelocity()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                if (dragging) settle(-foreground.translationX > actionWidthPx * 0.45f)
                recycleVelocity()
                return true
            }
        }
        return dragging
    }

    private fun settle(open: Boolean) {
        isOpen = open
        actionLayer.importantForAccessibility =
            if (open) View.IMPORTANT_FOR_ACCESSIBILITY_AUTO else View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        val target = if (open) -actionWidthPx.toFloat() else 0f
        if (open) actionLayer.visibility = VISIBLE
        foreground.animate().cancel()
        if (motionEnabled()) {
            foreground.animate().translationX(target).setDuration(190).setInterpolator(SWIPE_EASE)
                .withEndAction { if (!isOpen) actionLayer.visibility = INVISIBLE }.start()
        } else {
            foreground.translationX = target
            if (!open) actionLayer.visibility = INVISIBLE
        }
        if (open) onOpened?.invoke(this) else onClosed?.invoke(this)
    }

    /** Animate closed; callers may use it when scrolling, clicking another row, or changing tab. */
    fun close(animated: Boolean = true) {
        if (!isOpen && foreground.translationX == 0f) return
        isOpen = false
        actionLayer.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        foreground.animate().cancel()
        if (animated && motionEnabled()) {
            foreground.animate().translationX(0f).setDuration(170).setInterpolator(SWIPE_EASE)
                .withEndAction { if (!isOpen) actionLayer.visibility = INVISIBLE }.start()
        } else {
            foreground.translationX = 0f
            actionLayer.visibility = INVISIBLE
        }
        onClosed?.invoke(this)
    }

    private fun recycleVelocity() {
        velocity?.recycle()
        velocity = null
        dragging = false
    }
}

/**
 * Full-content tap-suppressing host for the four top-level pages.
 * It only claims a clear horizontal stroke that started outside interactive controls.
 */
@SuppressLint("ClickableViewAccessibility")
internal class SwipeTabHost(context: Context) : FrameLayout(context) {
    var canSwipe: () -> Boolean = { false }
    var onSwipe: (Int) -> Unit = {}
    var onEdge: (Int) -> Unit = {}
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    private var startKind = SwipeStart.BLANK
    private var claimed = false
    private var allowSwitch = false
    private var direction = 0

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (!canSwipe()) { reset(); return false }
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
                direction = 0
                claimed = false
                startKind = if (childCount > 0) classifyTouch(getChildAt(0), ev.x, ev.y) else SwipeStart.OWN_HORIZONTAL
                allowSwitch = startKind == SwipeStart.BLANK
            }
            MotionEvent.ACTION_POINTER_DOWN -> reset()
            MotionEvent.ACTION_MOVE -> if (!claimed &&
                (startKind == SwipeStart.BLANK || startKind == SwipeStart.CLICKABLE)
            ) {
                val dx = ev.x - downX
                val dy = ev.y - downY
                if (kotlin.math.abs(dx) > slop && kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.35f) {
                    direction = if (dx < 0) 1 else -1 // left -> next page, right -> previous page
                    claimed = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                    return true
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> reset()
        }
        return claimed
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (!claimed) return false
        when (ev.actionMasked) {
            MotionEvent.ACTION_MOVE -> return true
            MotionEvent.ACTION_UP -> {
                val distance = ev.x - downX
                val threshold = maxOf(slop * 2f, width * 0.12f)
                if (allowSwitch) {
                    if (kotlin.math.abs(distance) >= threshold && (distance < 0) == (direction > 0)) {
                        onSwipe(direction)
                    } else if (kotlin.math.abs(distance) > slop * 2) {
                        onEdge(direction)
                    }
                }
                reset()
                return true
            }
            MotionEvent.ACTION_CANCEL -> { reset(); return true }
        }
        return true
    }

    private fun reset() {
        startKind = SwipeStart.BLANK
        claimed = false
        allowSwitch = false
        direction = 0
    }
}

private enum class SwipeStart { BLANK, CLICKABLE, OWN_HORIZONTAL, TEXT_INPUT, ROW_SWIPE }

/**
 * Coordinate-aware hit classification. More specific gesture owners (the reveal row,
 * horizontal chip strip, text input) win before a generic clickable row or button.
 */
private fun classifyTouch(view: View, x: Float, y: Float): SwipeStart {
    if (view.visibility != View.VISIBLE) return SwipeStart.BLANK
    var childKind = SwipeStart.BLANK
    if (view is ViewGroup) {
        for (i in view.childCount - 1 downTo 0) {
            val child = view.getChildAt(i)
            if (child.visibility != View.VISIBLE) continue
            val cx = x + view.scrollX - child.left - child.translationX
            val cy = y + view.scrollY - child.top - child.translationY
            if (cx >= 0f && cy >= 0f && cx < child.width && cy < child.height) {
                childKind = classifyTouch(child, cx, cy)
                break
            }
        }
    }
    if (view is SwipeRevealRow) return SwipeStart.ROW_SWIPE
    if (view is HorizontalScrollView) return SwipeStart.OWN_HORIZONTAL
    if (view is android.widget.EditText) return SwipeStart.TEXT_INPUT
    if (childKind != SwipeStart.BLANK) return childKind
    return if (view.isClickable || view.isLongClickable || view.tag === PAGE_SWIPE_OPT_OUT) {
        SwipeStart.CLICKABLE
    } else SwipeStart.BLANK
}
