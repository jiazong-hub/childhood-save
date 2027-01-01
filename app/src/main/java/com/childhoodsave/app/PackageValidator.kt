package com.childhoodsave.app

import org.json.JSONObject
import java.util.zip.ZipFile

/**
 * 数据包结构校验（纯 Kotlin，可在 JVM 单元测试中直接跑）。
 * 只做“能否安全解压/是否是可识别的包”的判断，不执行包内任何内容。
 */
object PackageValidator {

    const val MAX_ENTRIES = 5000
    const val MAX_UNCOMPRESSED_BYTES = 1024L * 1024 * 1024

    private val GAME_ID = Regex("[a-z0-9][a-z0-9-]{1,63}")

    data class Validated(
        val gameId: String,
        val version: String,
        val versionCode: Int,
        val entry: String
    )

    fun validate(zip: ZipFile, expectedGameId: String? = null): Validated {
        val entries = zip.entries().toList()
        require(entries.isNotEmpty()) { tr("空包") }
        require(entries.size <= MAX_ENTRIES) { tr("包内条目过多") }

        var declaredBytes = 0L
        val names = HashSet<String>(entries.size)
        for (entry in entries) {
            val name = entry.name
            require(name.isNotEmpty()) { tr("空条目名") }
            require(!name.startsWith("/")) { trf("非法绝对路径: {0}", name) }
            require(!name.contains("..")) { trf("非法相对路径: {0}", name) }
            require(!name.contains("\\")) { trf("非法路径分隔符: {0}", name) }
            // Native dependencies ship inside the trusted launcher APK. A data package
            // is never an ELF delivery channel, regardless of which runtime reads it.
            require(!name.endsWith(".so", ignoreCase = true)) {
                trf("数据包不能包含原生库: {0}", name)
            }
            require(names.add(name)) { trf("重复条目: {0}", name) }
            declaredBytes += if (entry.size > 0) entry.size else 0
            require(declaredBytes <= MAX_UNCOMPRESSED_BYTES) { tr("解压后体积超过限制") }
        }

        val manifestEntry = zip.getEntry("manifest.json")
            ?: throw IllegalArgumentException(tr("缺少 manifest.json"))
        val manifest = JSONObject(
            zip.getInputStream(manifestEntry).bufferedReader().use { it.readText() }
        )
        require(!manifest.has("schemaVersion") || manifest.get("schemaVersion") == 1) {
            tr("不支持的数据包格式版本")
        }

        val gameId = manifest.optString("gameId")
        require(GAME_ID.matches(gameId)) { tr("gameId 不合法") }
        if (expectedGameId != null) require(gameId == expectedGameId) { tr("包 ID 与目录不一致") }

        val version = manifest.optString("version", "1.0.0")
        val versionCode = manifest.optInt("versionCode", 0)
        require(!manifest.has("versionCode") || (manifest.get("versionCode") is Int && versionCode > 0)) {
            tr("versionCode 必须是正整数")
        }
        val runtime = manifest.optJSONObject("runtime")
        require(runtime != null || !manifest.has("runtime")) { tr("runtime 格式不正确") }
        val runtimeId = runtime?.optString("id") ?: GameRuntimes.WEB_JS
        require(runtimeId in GameRuntimes.supported) {
            trf("不支持的运行时: {0}", runtimeId)
        }
        val entry = runtime?.optString("entry") ?: "game/index.html"
        require(entry.isNotBlank()) { tr("缺少入口文件") }
        require(zip.getEntry(entry)?.isDirectory == false) { trf("缺少入口文件: {0}", entry) }
        require(
            when (runtimeId) {
                GameRuntimes.FLASH_RUFFLE -> entry.endsWith(".swf", ignoreCase = true)
                GameRuntimes.WEB_JS -> entry.endsWith(".html", ignoreCase = true) ||
                    entry.endsWith(".htm", ignoreCase = true)
                // Native entries are the game-data marker consumed by the embedded
                // runtime; no executable is extracted from the ZIP. The registry reads
                // this exact directory, so validation and launch use one constant.
                GameRuntimes.NATIVE_ROADRASH_V1 -> entry == GameRuntimes.NATIVE_ROADRASH_ENTRY
                // Bounce ships as a runtime shell only: the player imports their own
                // Bounce.jar on first play, so the package just carries the marker.
                GameRuntimes.NATIVE_BOUNCE_V1 -> entry == GameRuntimes.NATIVE_BOUNCE_ENTRY
                else -> false
            }
        ) { trf("入口文件与运行时不匹配: {0}", entry) }
        if (runtime != null && runtime.has("lifecycle")) {
            val lifecycle = runtime.opt("lifecycle")
            require(runtimeId == GameRuntimes.WEB_JS && lifecycle == WEB_LIFECYCLE_HOST_PAUSE_V1) {
                trf("不支持的宿主生命周期: {0}", lifecycle?.toString() ?: "null")
            }
        }

        return Validated(gameId, version, versionCode, entry)
    }
}
