package com.childhoodsave.app

import android.content.Context
import org.json.JSONObject

data class GameInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val platform: String,
    val year: Int,
    val version: String,
    val versionCode: Int,
    val builtin: Boolean,
    val description: String,
    val sizeLabel: String,
    val author: String = "",
    val controls: String = "",
    val hasSave: Boolean = false,
    val cover: String = "",
    val download: GameDownload? = null,
    val directoryCover: DirectoryCover? = null,
    /** 详情页的展开介绍（多段）；旧包/旧目录没有该字段时退回 description。 */
    val intro: String = "",
    /** 详情页的短看点；最多展示 6 条。 */
    val highlights: List<String> = emptyList()
)

object Catalog {

    fun parse(text: String, online: Boolean = false): List<GameInfo> {
        val root = JSONObject(text)
        require(root.optInt("schema") == 1) { "不支持的目录格式" }
        val entries = root.getJSONArray("games")
        val games = linkedMapOf<String, GameInfo>()
        for (index in 0 until entries.length()) {
            val item = entries.getJSONObject(index)
            val id = item.getString("id")
            require(id.matches(Regex("[a-z0-9][a-z0-9-]{1,63}"))) { "目录游戏 ID 无效" }
            val versionCode = item.optInt("versionCode", 1)
            val download = if (online) item.optJSONObject("download")?.let {
                GameDownload(
                    it.getString("url"), it.getLong("bytes"), it.getString("sha256"),
                    versionCode, it.optInt("minLauncherVersionCode", 1)
                )
            } else null
            val game = GameInfo(
                id = id,
                title = item.optString("title", id).ifBlank { id },
                subtitle = item.optString("subtitle"),
                platform = item.optString("platform"),
                year = item.optInt("year"),
                version = item.optString("version", "1.0.0"),
                versionCode = versionCode,
                builtin = !online && item.optBoolean("builtin"),
                description = item.optString("description"),
                sizeLabel = download?.let { formatSize(it.bytes) }.orEmpty(),
                author = item.optString("author"),
                controls = item.optString("controls"),
                hasSave = item.optBoolean("hasSave"),
                download = download,
                directoryCover = if (online) item.optJSONObject("coverAsset")?.let {
                    DirectoryCover(it.getString("url"), it.getLong("bytes"), it.getString("sha256"))
                } else null,
                intro = item.optString("intro"),
                highlights = highlightsOf(item)
            )
            require(games.put(id, game) == null) { "目录含重复游戏 ID" }
        }
        return games.values.toList()
    }

    fun load(ctx: Context, installer: GameInstaller): List<GameInfo> {
        val text = ctx.assets.open("catalog.json").bufferedReader().use { it.readText() }
        val games = parse(text).filter { !it.builtin || BuildConfig.DEBUG }
            .associateByTo(linkedMapOf()) { it.id }
        for (game in OnlineCatalog.cached(ctx)) {
            if (games[game.id]?.builtin != true) games[game.id] = game
        }

        for (id in installer.installedIds().sorted()) {
            val manifest = installer.manifest(id) ?: continue
            val titleObj = manifest.optJSONObject("title")
            val title = titleObj?.optString("zh-CN")?.takeIf { it.isNotBlank() }
                ?: titleObj?.optString("en")?.takeIf { it.isNotBlank() }
                ?: id
            val listing = games[id]
            games[id] = GameInfo(
                id = id,
                title = title,
                subtitle = manifest.optString("subtitle", "本地导入"),
                platform = manifest.optString("platform", "Local"),
                year = manifest.optInt("year", 0),
                version = manifest.optString("version", "1.0.0"),
                versionCode = manifest.optInt("versionCode", 0),
                builtin = listing?.builtin == true,
                description = manifest.optString("description", ""),
                sizeLabel = "",
                author = manifest.optString("author", ""),
                controls = manifest.optString("controls", ""),
                hasSave = manifest.optBoolean("hasSave", false),
                cover = manifest.optString("cover", ""),
                download = listing?.download,
                directoryCover = listing?.directoryCover,
                intro = manifest.optString("intro").takeIf { it.isNotBlank() }
                    ?: listing?.intro.orEmpty(),
                highlights = highlightsOf(manifest).ifEmpty { listing?.highlights.orEmpty() }
            )
        }
        return games.values.toList()
    }

    private fun highlightsOf(item: JSONObject): List<String> {
        val array = item.optJSONArray("highlights") ?: return emptyList()
        return (0 until array.length())
            .mapNotNull { index -> array.optString(index).trim().takeIf { it.isNotEmpty() } }
            .take(6)
    }
}

data class GameDownload(
    val url: String,
    val bytes: Long,
    val sha256: String,
    val versionCode: Int,
    val minLauncherVersionCode: Int
) {
    internal val file = VerifiedDownload(url, bytes, sha256)

    init {
        require(versionCode > 0 && minLauncherVersionCode > 0)
    }
}


data class DirectoryCover(val url: String, val bytes: Long, val sha256: String) {
    internal val file = VerifiedDownload(url, bytes, sha256)

    init {
        require(bytes <= 2L * 1024 * 1024) { "目录封面文件过大" }
    }
}
