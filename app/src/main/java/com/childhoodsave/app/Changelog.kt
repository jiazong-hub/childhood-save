package com.childhoodsave.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** 某个版本的中英文简要更新内容；versionCode 是该日志所属版本域内（启动器或某个数据包）的代码。 */
data class ChangelogEntry(
    val versionCode: Int,
    val version: String,
    val changes: Map<String, List<String>>
) {
    fun lines(language: AppLanguage = LanguageManager.current): List<String> {
        val english = language == AppLanguage.EN
        val candidates = if (english) listOf("en", "zh", "zh-cn") else listOf("zh", "zh-cn", "en")
        for (key in candidates) {
            val lines = changes[key]?.takeIf { it.isNotEmpty() }
            if (lines != null) return lines
        }
        return changes.values.firstOrNull { it.isNotEmpty() }.orEmpty()
    }
}

/**
 * 启动器更新清单与数据包清单共用同一套日志结构：
 *   {"versionCode": 19, "version": "0.1.18", "changes": {"zh": ["…"], "en": ["…"]}}
 *
 * 两边的日志各自独立：启动器从内置 assets/launcher-changelog.json 与 launcher.json 读取；
 * 数据包从包内 manifest.json（及由它生成的 catalog 条目）读取。本对象只负责解析、筛选与排版。
 */
object Changelog {
    const val LAUNCHER_ASSET = "launcher-changelog.json"

    fun parse(array: JSONArray?): List<ChangelogEntry> {
        if (array == null) return emptyList()
        val byCode = LinkedHashMap<Int, ChangelogEntry>()
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val code = item.optInt("versionCode", 0)
            if (code <= 0) continue
            val changes = linkedMapOf<String, List<String>>()
            val rawChanges = item.optJSONObject("changes")
            if (rawChanges != null) {
                for (key in rawChanges.keys()) {
                    val values = rawChanges.optJSONArray(key) ?: continue
                    val lines = (0 until values.length()).mapNotNull { i ->
                        values.optString(i).trim().takeIf { it.isNotEmpty() }
                    }
                    if (lines.isNotEmpty()) changes[key.lowercase()] = lines
                }
            }
            if (changes.isEmpty()) continue
            val version = item.optString("version").trim().ifBlank { code.toString() }
            byCode.putIfAbsent(code, ChangelogEntry(code, version, changes))
        }
        return byCode.values.sortedByDescending { it.versionCode }
    }

    fun parseRoot(text: String): List<ChangelogEntry> = runCatching {
        parse(JSONObject(text).optJSONArray("changelog"))
    }.getOrDefault(emptyList())

    /** 构建时随 APK 一起打包的启动器历史；断网时也可读。 */
    fun loadLauncher(context: Context): List<ChangelogEntry> = runCatching {
        context.assets.open(LAUNCHER_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }.getOrNull()?.let(::parseRoot).orEmpty()

    fun latestUpTo(entries: List<ChangelogEntry>, maxCode: Int): ChangelogEntry? =
        entries.filter { it.versionCode <= maxCode }.maxByOrNull { it.versionCode }

    /** (afterCode, throughCode] 范围内的条目，新版本在前。 */
    fun between(
        entries: List<ChangelogEntry>,
        afterCode: Int,
        throughCode: Int
    ): List<ChangelogEntry> = entries
        .filter { it.versionCode in (afterCode + 1)..throughCode }
        .sortedByDescending { it.versionCode }

    fun format(entries: List<ChangelogEntry>, language: AppLanguage = LanguageManager.current): String =
        entries.joinToString("\n\n") { entry ->
            "v${entry.version}\n" + entry.lines(language).joinToString("\n") { "• $it" }
        }

    /**
     * 已安装来源（内置启动器快照 / 数据包 manifest）优先；目录或在线更新清单可以补上尚未安装的新版本。
     * 同一 versionCode 不重复，按新版本在前排序。
     */
    fun merge(primary: List<ChangelogEntry>, extras: List<ChangelogEntry>): List<ChangelogEntry> {
        val byCode = LinkedHashMap<Int, ChangelogEntry>()
        primary.forEach { byCode.putIfAbsent(it.versionCode, it) }
        extras.forEach { byCode.putIfAbsent(it.versionCode, it) }
        return byCode.values.sortedByDescending { it.versionCode }
    }
}
