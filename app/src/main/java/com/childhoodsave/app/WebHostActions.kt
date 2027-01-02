package com.childhoodsave.app

import org.json.JSONObject
import org.json.JSONTokener

/**
 * Optional web-js to host action bridge.
 *
 * The launcher exposes [JS_OBJECT_NAME] only when the current WebView supports
 * AndroidX WebKit's WebMessageListener. A web game can then finish its own quit
 * flow and post a JSON string requesting [EXIT_TO_LAUNCHER]. The host accepts
 * only the current game's main document at the expected virtual origin.
 */
internal object WebHostActions {
    const val JS_OBJECT_NAME = "__childhoodHost"
    const val PROTOCOL = "host-actions-v1"
    const val EXIT_TO_LAUNCHER = "exit-to-launcher"
    const val MAX_MESSAGE_LENGTH = 512

    fun isExitRequest(
        message: String?,
        isMainFrame: Boolean,
        sourceOrigin: String?,
        host: String
    ): Boolean {
        if (!isMainFrame) return false
        if (sourceOrigin == null) return false
        if (!sourceOrigin.trimEnd('/').equals("https://$host", ignoreCase = true)) return false
        if (message.isNullOrEmpty() || message.length > MAX_MESSAGE_LENGTH) return false

        val tokener = JSONTokener(message)
        val payload = runCatching { tokener.nextValue() }.getOrNull() as? JSONObject ?: return false
        if (tokener.more()) return false
        return payload.optString("protocol") == PROTOCOL &&
            payload.optString("action") == EXIT_TO_LAUNCHER
    }
}
