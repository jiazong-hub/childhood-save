package com.childhoodsave.app

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock

/**
 * Foreground playtime accounting for native game activities. This mirrors the existing
 * WebView session cadence (30-second checkpoints, flush on pause) and can be reused by
 * future embedded native runtimes.
 */
internal class PlaytimeSession(private val gameId: String, context: Context) {
    private val store = PlaytimeStore(context.applicationContext)
    private val handler = Handler(Looper.getMainLooper())
    private var startedAt = 0L

    private val checkpoint = object : Runnable {
        override fun run() {
            if (startedAt == 0L) return
            flush(resetTimer = true)
            handler.postDelayed(this, CHECKPOINT_MS)
        }
    }

    fun start() {
        if (startedAt != 0L) return
        startedAt = SystemClock.elapsedRealtime()
        handler.removeCallbacks(checkpoint)
        handler.postDelayed(checkpoint, CHECKPOINT_MS)
    }

    fun stop() {
        handler.removeCallbacks(checkpoint)
        flush(resetTimer = false)
    }

    private fun flush(resetTimer: Boolean) {
        val started = startedAt
        if (started == 0L) return
        val now = SystemClock.elapsedRealtime()
        val elapsed = (now - started).coerceAtLeast(0L)
        if (elapsed > 0L) store.add(gameId, elapsed)
        startedAt = if (resetTimer) now else 0L
    }

    private companion object {
        const val CHECKPOINT_MS = 30_000L
    }
}
