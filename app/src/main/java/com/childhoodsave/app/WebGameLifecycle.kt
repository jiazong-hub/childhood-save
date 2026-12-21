package com.childhoodsave.app

import org.json.JSONObject

/**
 * 通用 Web 游戏宿主生命周期契约。
 *
 * 数据包在 runtime.lifecycle 显式声明后，页面提供幂等的
 * window.__childhoodSetPaused(paused)：同步停止或恢复自己的时钟、输入和声音，
 * 并返回 true 表示已应用。宿主只负责在正确的生命周期时点调用它。
 */
internal const val WEB_LIFECYCLE_HOST_PAUSE_V1 = "host-pause-v1"

internal fun supportsHostPause(manifest: JSONObject?): Boolean {
    val runtime = manifest?.optJSONObject("runtime") ?: return false
    // 与 PackageValidator 的旧包兼容默认一致：runtime 存在但没有 id 时按 web-js。
    return runtime.optString("id").ifBlank { "web-js" } == "web-js" &&
        runtime.optString("lifecycle") == WEB_LIFECYCLE_HOST_PAUSE_V1
}

/** 应用不在前台、启动器遮罩打开或正在结束时，属于原版最小化等价的暂停态。 */
internal fun isGameSuspended(foreground: Boolean, overlayPaused: Boolean, finishing: Boolean): Boolean =
    !foreground || overlayPaused || finishing

internal fun webHostPauseScript(suspend: Boolean): String {
    val value = if (suspend) "true" else "false"
    return "(function(){try{var f=window.__childhoodSetPaused;" +
        "if(typeof f!=='function')return 'missing';" +
        "return f($value)===true?'ok':'rejected';}catch(e){return 'error';}})()"
}

internal fun webHostPauseResult(rawValue: String?): String? {
    return when (rawValue) {
        "\"ok\"" -> "ok"
        "\"missing\"" -> "missing"
        "\"rejected\"" -> "rejected"
        "\"error\"" -> "error"
        else -> null
    }
}

internal fun webHostPauseAccepted(rawValue: String?): Boolean =
    webHostPauseResult(rawValue) == "ok"
