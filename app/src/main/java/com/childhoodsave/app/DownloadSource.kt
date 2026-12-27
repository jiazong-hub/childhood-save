package com.childhoodsave.app

import android.content.Context
import org.json.JSONObject
import java.io.IOException

/** 启动器的下载来源：自动（Gitee 优先）/ Gitee / GitHub。 */
enum class DownloadSource(val key: String) {
    AUTO("auto"),
    GITEE("gitee"),
    GITHUB("github");

    fun label(): String = when (this) {
        AUTO -> tr("自动（Gitee 优先）")
        GITEE -> "Gitee"
        GITHUB -> "GitHub"
    }

    fun orderedChoices(): List<DownloadSource> = when (this) {
        AUTO -> listOf(GITEE, GITHUB)
        else -> listOf(this)
    }

    companion object {
        fun fromKey(key: String?): DownloadSource? = entries.firstOrNull { it.key == key }
    }
}

/**
 * How one concrete download should use the selected source.
 * attempts is empty when the selected manual source is not available for this file;
 * switchTo then names the available source to offer before starting.
 */
internal data class DownloadSourcePlan(
    val attempts: List<DownloadSource>,
    val switchTo: DownloadSource? = null
)

internal fun planDownloadSources(
    selected: DownloadSource,
    available: Set<DownloadSource>
): DownloadSourcePlan {
    val attempts = selected.orderedChoices().filter { it in available }
    if (attempts.isNotEmpty()) return DownloadSourcePlan(attempts)
    val switchTo = if (selected == DownloadSource.AUTO) null else {
        DownloadSourceSettings.alternate(selected)?.takeIf { it in available }
    }
    return DownloadSourcePlan(emptyList(), switchTo)
}

/** After a failed manual-source attempt, the source to offer switching to (never in AUTO). */
internal fun alternativeDownloadSource(
    selected: DownloadSource,
    available: Set<DownloadSource>
): DownloadSource? {
    if (selected == DownloadSource.AUTO) return null
    return DownloadSourceSettings.alternate(selected)?.takeIf { it in available }
}

internal object DownloadSourceSettings {
    private const val PREFS = "childhood_save"
    private const val KEY = "download_source"

    fun selected(context: Context): DownloadSource =
        DownloadSource.fromKey(prefs(context).getString(KEY, null)) ?: DownloadSource.AUTO

    fun setSelected(context: Context, source: DownloadSource) {
        prefs(context).edit().putString(KEY, source.key).apply()
    }

    fun order(context: Context): List<DownloadSource> = selected(context).orderedChoices()

    fun alternate(source: DownloadSource): DownloadSource? = when (source) {
        DownloadSource.GITEE -> DownloadSource.GITHUB
        DownloadSource.GITHUB -> DownloadSource.GITEE
        DownloadSource.AUTO -> null
    }

    fun catalogUrl(source: DownloadSource): String? = when (source) {
        DownloadSource.GITEE -> BuildConfig.GITEE_CATALOG_URL
        DownloadSource.GITHUB -> BuildConfig.CATALOG_URL
        DownloadSource.AUTO -> ""
    }.takeIf { it.isNotBlank() }

    fun launcherUrl(source: DownloadSource): String? = when (source) {
        DownloadSource.GITEE -> BuildConfig.GITEE_LAUNCHER_UPDATE_URL
        DownloadSource.GITHUB -> BuildConfig.LAUNCHER_UPDATE_URL
        DownloadSource.AUTO -> ""
    }.takeIf { it.isNotBlank() }

    fun hasCatalog(): Boolean =
        BuildConfig.CATALOG_URL.isNotBlank() || BuildConfig.GITEE_CATALOG_URL.isNotBlank()

    fun hasLauncherUpdate(): Boolean =
        BuildConfig.LAUNCHER_UPDATE_URL.isNotBlank() || BuildConfig.GITEE_LAUNCHER_UPDATE_URL.isNotBlank()

    fun catalogEndpoints(context: Context): List<Pair<DownloadSource, String>> =
        order(context).mapNotNull { source -> catalogUrl(source)?.let { source to it } }

    fun launcherEndpoints(context: Context): List<Pair<DownloadSource, String>> =
        order(context).mapNotNull { source -> launcherUrl(source)?.let { source to it } }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

/** 网络失败（无连接、DNS、TLS、超时、HTTP 状态）才建议用户切换数据源；校验失败不算。 */
internal fun Throwable.isConnectionFailure(): Boolean = this is IOException

/** 读取下载项的可选 mirrors 对象：{"gitee": "https://…"}。 */
internal fun mirrorsOf(obj: JSONObject?): Map<String, String> {
    if (obj == null) return emptyMap()
    val result = linkedMapOf<String, String>()
    val keys = obj.keys()
    while (keys.hasNext()) {
        val key = keys.next()
        val value = obj.optString(key).trim()
        if (value.isNotEmpty()) result[key.lowercase()] = value
    }
    return result
}
