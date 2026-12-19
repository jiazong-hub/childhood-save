package com.childhoodsave.app

import org.json.JSONObject
import java.util.zip.ZipFile

/**
 * 数据包结构校验（纯 Kotlin，可在 JVM 单元测试中直接跑）。
 * 只做“能否安全解压/是否是可识别的包”的判断，不执行包内任何内容。
 */
object PackageValidator {

    const val MAX_ENTRIES = 5000
    const val MAX_UNCOMPRESSED_BYTES = 512L * 1024 * 1024

    private val GAME_ID = Regex("[a-z0-9][a-z0-9-]{1,63}")

    data class Validated(
        val gameId: String,
        val version: String,
        val versionCode: Int,
        val entry: String
    )

    fun validate(zip: ZipFile, expectedGameId: String? = null): Validated {
        val entries = zip.entries().toList()
        require(entries.isNotEmpty()) { "空包" }
        require(entries.size <= MAX_ENTRIES) { "包内条目过多" }

        var declaredBytes = 0L
        val names = HashSet<String>(entries.size)
        for (entry in entries) {
            val name = entry.name
            require(name.isNotEmpty()) { "空条目名" }
            require(!name.startsWith("/")) { "非法绝对路径: $name" }
            require(!name.contains("..")) { "非法相对路径: $name" }
            require(!name.contains("\\")) { "非法路径分隔符: $name" }
            require(names.add(name)) { "重复条目: $name" }
            declaredBytes += if (entry.size > 0) entry.size else 0
            require(declaredBytes <= MAX_UNCOMPRESSED_BYTES) { "解压后体积超过限制" }
        }

        val manifestEntry = zip.getEntry("manifest.json")
            ?: throw IllegalArgumentException("缺少 manifest.json")
        val manifest = JSONObject(
            zip.getInputStream(manifestEntry).bufferedReader().use { it.readText() }
        )
        require(!manifest.has("schemaVersion") || manifest.get("schemaVersion") == 1) {
            "不支持的数据包格式版本"
        }

        val gameId = manifest.optString("gameId")
        require(GAME_ID.matches(gameId)) { "gameId 不合法" }
        if (expectedGameId != null) require(gameId == expectedGameId) { "包 ID 与目录不一致" }

        val version = manifest.optString("version", "1.0.0")
        val versionCode = manifest.optInt("versionCode", 0)
        require(!manifest.has("versionCode") || (manifest.get("versionCode") is Int && versionCode > 0)) {
            "versionCode 必须是正整数"
        }
        val runtime = manifest.optJSONObject("runtime")
        require(runtime != null || !manifest.has("runtime")) { "runtime 格式不正确" }
        val runtimeId = runtime?.optString("id") ?: "web-js"
        require(runtimeId == "web-js" || runtimeId == "flash-ruffle") { "不支持的运行时: $runtimeId" }
        val entry = runtime?.optString("entry") ?: "game/index.html"
        require(entry.isNotBlank()) { "缺少入口文件" }
        require(zip.getEntry(entry)?.isDirectory == false) { "缺少入口文件: $entry" }
        require(
            if (runtimeId == "flash-ruffle") entry.endsWith(".swf", ignoreCase = true)
            else entry.endsWith(".html", ignoreCase = true) || entry.endsWith(".htm", ignoreCase = true)
        ) { "入口文件与运行时不匹配: $entry" }

        return Validated(gameId, version, versionCode, entry)
    }
}
