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
    val description: String,
    val sizeLabel: String,
    val author: String = "",
    val controls: String = "",
    val hasSave: Boolean = false,
    val cover: String = "",
    /** 详情页“参考底座”署名：GitHub owner/repo；空串表示无外部参考底座。 */
    val base: String = "",
    val download: GameDownload? = null,
    val directoryCover: DirectoryCover? = null,
    /** 详情页的展开介绍（多段）；旧包/旧目录没有该字段时退回 description。 */
    val intro: String = "",
    /** 详情页的短看点；最多展示 6 条。 */
    val highlights: List<String> = emptyList(),
    /** 该数据包自己的版本历史（来自包内 manifest；目录中的副本仅供下载前展示）。 */
    val changelog: List<ChangelogEntry> = emptyList(),
    /**
     * 是否属于已成功缓存的在线目录。
     * 本机手动导入但尚未上架的包也会进入统一列表供“我的游戏”使用，但不得出现在游戏库。
     */
    val catalogListed: Boolean = true
)

object Catalog {

    fun parse(
        text: String,
        online: Boolean = false,
        language: AppLanguage = LanguageManager.current
    ): List<GameInfo> {
        val root = JSONObject(text)
        require(root.optInt("schema") == 1) { tr("不支持的目录格式") }
        val entries = root.getJSONArray("games")
        val games = linkedMapOf<String, GameInfo>()
        for (index in 0 until entries.length()) {
            val item = entries.getJSONObject(index)
            val id = item.getString("id")
            require(id.matches(Regex("[a-z0-9][a-z0-9-]{1,63}"))) { tr("目录游戏 ID 无效") }
            val versionCode = item.optInt("versionCode", 1)
            val download = if (online) item.optJSONObject("download")?.let {
                GameDownload(
                    it.getString("url"), it.getLong("bytes"), it.getString("sha256"),
                    versionCode, it.optInt("minLauncherVersionCode", 1),
                    mirrorsOf(it.optJSONObject("mirrors"))
                )
            } else null
            val game = GameInfo(
                id = id,
                title = localizedTitle(item, language, id),
                subtitle = localizedString(item, "subtitle", language),
                platform = item.optString("platform"),
                year = item.optInt("year"),
                version = item.optString("version", "1.0.0"),
                versionCode = versionCode,
                description = localizedString(item, "description", language),
                sizeLabel = download?.let { formatSize(it.bytes) }.orEmpty(),
                author = item.optString("author"),
                base = item.optString("base").trim(),
                controls = localizedString(item, "controls", language),
                hasSave = item.optBoolean("hasSave"),
                download = download,
                directoryCover = if (online) item.optJSONObject("coverAsset")?.let {
                    DirectoryCover(
                        it.getString("url"), it.getLong("bytes"), it.getString("sha256"),
                        mirrorsOf(it.optJSONObject("mirrors"))
                    )
                } else null,
                intro = localizedString(item, "intro", language),
                highlights = highlightsOf(item, language),
                changelog = Changelog.parse(item.optJSONArray("changelog"))
            )
            require(games.put(id, game) == null) { tr("目录含重复游戏 ID") }
        }
        return games.values.toList()
    }

    fun load(
        ctx: Context,
        installer: GameInstaller,
        language: AppLanguage = LanguageManager.current
    ): List<GameInfo> {
        // 启动器不内置任何具体游戏资料。在线目录只来自上次成功刷新的本地缓存；
        // 已安装游戏再由各自数据包内的 manifest 提供事实资料。
        val games = linkedMapOf<String, GameInfo>()
        for (game in OnlineCatalog.cached(ctx, language)) {
            games[game.id] = game
        }

        for (id in installer.installedIds().sorted()) {
            val manifest = installer.manifest(id) ?: continue
            val listing = games[id]
            games[id] = GameInfo(
                id = id,
                title = localizedTitle(manifest, language, id),
                subtitle = localizedString(manifest, "subtitle", language).ifBlank { tr("本地导入") },
                platform = manifest.optString("platform", "Local"),
                year = manifest.optInt("year", 0),
                version = manifest.optString("version", "1.0.0"),
                versionCode = manifest.optInt("versionCode", 0),
                catalogListed = listing != null,
                description = localizedString(manifest, "description", language),
                sizeLabel = "",
                author = manifest.optString("author", ""),
                base = manifest.optString("base", "").trim().ifBlank { listing?.base.orEmpty().trim() },
                controls = localizedString(manifest, "controls", language),
                hasSave = manifest.optBoolean("hasSave", false),
                cover = manifest.optString("cover", ""),
                download = listing?.download,
                directoryCover = listing?.directoryCover,
                intro = localizedString(manifest, "intro", language).takeIf { it.isNotBlank() }
                    ?: listing?.intro.orEmpty(),
                highlights = highlightsOf(manifest, language).ifEmpty { listing?.highlights.orEmpty() },
                changelog = Changelog.merge(
                    Changelog.parse(manifest.optJSONArray("changelog")),
                    listing?.changelog.orEmpty()
                )
            )
        }
        return games.values.toList()
    }

    /** 游戏库只展示目录成员；本机额外安装的未知包由“我的游戏”独立承担。 */
    fun libraryGames(games: List<GameInfo>): List<GameInfo> = games.filter { it.catalogListed }

    private fun languageKey(language: AppLanguage): String =
        if (language == AppLanguage.EN) "en" else "zh"

    private fun JSONObject.localizedObject(language: AppLanguage): JSONObject? =
        optJSONObject("locales")?.optJSONObject(languageKey(language))

    /** locales.<lang> 优先；缺字段时回退到旧版基础字段（兼容旧包/旧目录）。 */
    private fun localizedString(item: JSONObject, key: String, language: AppLanguage): String {
        val translated = item.localizedObject(language)?.optString(key).orEmpty()
        if (translated.isNotBlank()) return translated
        return (item.opt(key) as? String).orEmpty()
    }

    /**
     * title 有两代结构：旧目录是字符串，数据包/新目录可以是 { "zh-CN": …, "en": … }。
     * 先看 locales.<lang>.title，再按语言选择 title 对象，最后回退到给定默认值。
     */
    private fun localizedTitle(item: JSONObject, language: AppLanguage, fallback: String): String {
        val translated = item.localizedObject(language)?.optString("title").orEmpty()
        if (translated.isNotBlank()) return translated
        val raw = item.opt("title")
        val candidate = when (raw) {
            is JSONObject -> {
                val keys = if (language == AppLanguage.EN) {
                    listOf("en", "zh-CN", "zh")
                } else {
                    listOf("zh-CN", "zh", "en")
                }
                keys.asSequence().map { raw.optString(it) }.firstOrNull { it.isNotBlank() }.orEmpty()
            }
            is String -> raw
            else -> ""
        }
        return candidate.ifBlank { fallback }
    }

    private fun highlightsOf(item: JSONObject, language: AppLanguage): List<String> {
        val translated = item.localizedObject(language)?.optJSONArray("highlights")
        val array = translated?.takeIf { it.length() > 0 } ?: item.optJSONArray("highlights")
            ?: return emptyList()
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
    val minLauncherVersionCode: Int,
    val mirrors: Map<String, String> = emptyMap()
) {
    internal val file = VerifiedDownload(url, bytes, sha256, mirrors)

    init {
        require(versionCode > 0 && minLauncherVersionCode > 0)
    }
}


data class DirectoryCover(
    val url: String,
    val bytes: Long,
    val sha256: String,
    val mirrors: Map<String, String> = emptyMap()
) {
    internal val file = VerifiedDownload(url, bytes, sha256, mirrors)

    init {
        require(bytes <= 2L * 1024 * 1024) { tr("目录封面文件过大") }
    }
}
