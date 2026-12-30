package com.childhoodsave.app

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.Bundle
import android.util.Log

/**
 * Foreground playtime accounting for native game activities, which run in their own
 * process. The cadence mirrors the WebView session (30-second checkpoints, flush on
 * pause), but each increment is reported synchronously to [PlaytimeProvider] because
 * the main process is the only writer of the shared playtime store.
 */
internal class PlaytimeSession(private val gameId: String, context: Context) {
    private val resolver = context.applicationContext.contentResolver
    private val uri = PlaytimeIpc.uri(context.applicationContext)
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
        if (elapsed > 0L) report(elapsed)
        startedAt = if (resetTimer) now else 0L
    }

    private fun report(durationMs: Long) {
        val extras = Bundle().apply {
            putString(PlaytimeIpc.EXTRA_GAME_ID, gameId)
            putLong(PlaytimeIpc.EXTRA_DURATION_MS, durationMs)
        }
        runCatching {
            resolver.call(uri, PlaytimeIpc.METHOD_ADD, null, extras)
        }.onFailure {
            // A failed report must never interrupt the game or its normal exit.
            Log.w(TAG, "Unable to report playtime", it)
        }
    }

    private companion object {
        const val CHECKPOINT_MS = 30_000L
        const val TAG = "PlaytimeSession"
    }
}
