package com.childhoodsave.app

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Bundle

/**
 * Contract for reporting playtime from a native runtime process to the main process.
 *
 * Native runtimes run in their own processes, so they must not write [PlaytimeStore]'s
 * SharedPreferences directly. The main process owns the store; runtimes send small
 * duration increments through [PlaytimeProvider] instead. The call is synchronous, so
 * the final segment is recorded before the runtime pauses and releases its process.
 */
internal object PlaytimeIpc {
    const val METHOD_ADD = "add"
    const val EXTRA_GAME_ID = "gameId"
    const val EXTRA_DURATION_MS = "durationMs"
    private const val AUTHORITY_SUFFIX = ".playtime"

    fun uri(context: Context): Uri = Uri.parse("content://${context.packageName}$AUTHORITY_SUFFIX")
}

/**
 * Lives in the launcher's main process and is the only writer of playtime shared by
 * WebView and native games. [androidx.core.content.FileProvider] remains the only
 * other provider; this one is not exported and exposes no query surface.
 */
class PlaytimeProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        if (method != PlaytimeIpc.METHOD_ADD) return null
        val context = context ?: return null
        val gameId = extras?.getString(PlaytimeIpc.EXTRA_GAME_ID)
        val durationMs = extras?.getLong(PlaytimeIpc.EXTRA_DURATION_MS, 0L) ?: 0L
        if (gameId.isNullOrBlank() || durationMs <= 0L) return null
        PlaytimeStore(context).add(gameId, durationMs)
        return null
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}
