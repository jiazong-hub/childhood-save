package com.childhoodsave.app

import android.content.Context

internal data class PlaytimeParts(val days: Long, val hours: Long, val minutes: Long)
internal data class PaddedPlaytime(val days: String, val hours: String, val minutes: String)

/** Split milliseconds into display parts; seconds are intentionally truncated. */
internal fun playtimeParts(durationMs: Long): PlaytimeParts {
    val totalMinutes = durationMs.coerceAtLeast(0L) / 60_000L
    return PlaytimeParts(
        days = totalMinutes / 1_440L,
        hours = (totalMinutes % 1_440L) / 60L,
        minutes = totalMinutes % 60L
    )
}

/** Display fields are zero-padded to at least two digits; days >= 100 keep every digit. */
internal fun paddedPlaytime(durationMs: Long): PaddedPlaytime {
    val parts = playtimeParts(durationMs)
    return PaddedPlaytime(
        days = parts.days.toString().padStart(2, '0'),
        hours = parts.hours.toString().padStart(2, '0'),
        minutes = parts.minutes.toString().padStart(2, '0')
    )
}

/**
 * Per-game cumulative play time, stored in app-private preferences keyed only by gameId.
 * It survives launcher and game updates and is deliberately untouched by GameInstaller.uninstall().
 * Uninstalling the launcher removes it with the rest of the app-private data.
 */
internal class PlaytimeStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun millisecondsFor(gameId: String): Long =
        prefs.getLong(KEY_PREFIX + gameId, 0L).coerceAtLeast(0L)

    fun add(gameId: String, durationMs: Long) {
        if (gameId.isBlank() || durationMs <= 0L) return
        prefs.edit().putLong(KEY_PREFIX + gameId, millisecondsFor(gameId) + durationMs).apply()
    }

    /** Total play time is always derived from per-game records, never tracked separately. */
    fun totalMilliseconds(): Long = prefs.all.asSequence()
        .filter { it.key.startsWith(KEY_PREFIX) }
        .sumOf { (it.value as? Long)?.coerceAtLeast(0L) ?: 0L }

    private companion object {
        const val PREFS = "childhood_playtime"
        const val KEY_PREFIX = "game:"
    }
}
