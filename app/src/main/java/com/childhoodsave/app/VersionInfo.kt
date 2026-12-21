package com.childhoodsave.app

/** 按实际点击动作返回按钮文案，避免「获取」掩盖下载与本地导入的区别。 */
fun gameActionLabel(installed: Boolean, hasDownload: Boolean): String = when {
    installed -> tr("开始游戏")
    hasDownload -> tr("下载")
    else -> tr("本地导入")
}

/**
 * The three detail stat cards. A missing install is never printed underneath
 * the label "已安装版本": before installation the middle card describes the
 * downloadable package instead, while the truthful state is "未安装 / 安装状态"
 * only when no download is available either.
 *
 * Returned pairs are (value, label), matching statCard(value, label).
 */
fun detailStats(
    year: Int,
    version: String,
    installed: Boolean,
    installedVersion: String?,
    downloadBytes: Long?,
    installBytes: Long?
): List<Pair<String, String>> {
    val releaseCard = when {
        installed && !installedVersion.isNullOrBlank() -> installedVersion to tr("已安装版本")
        installed -> tr("已安装") to tr("安装状态")
        downloadBytes != null -> version to tr("可下载版本")
        else -> tr("未安装") to tr("安装状态")
    }
    val sizeCard = when {
        installed -> formatSize(installBytes ?: 0L) to tr("安装占用")
        downloadBytes != null -> formatSize(downloadBytes) to tr("下载大小")
        else -> version to tr("游戏版本")
    }
    return listOf(
        (year.takeIf { it > 0 }?.toString() ?: "—") to tr("发行年份"),
        releaseCard,
        sizeCard
    )
}

/** 详情「版本信息」的正文：把版本、下载大小与安装占用分开说明。 */
fun versionInfoText(
    version: String,
    versionCode: Int,
    installedVersion: String?,
    downloadBytes: Long?,
    installBytes: Long?
): String {
    val lines = ArrayList<String>()
    lines.add(trf("版本 {0}（versionCode {1}）", version, versionCode))
    lines.add(
        if (installedVersion.isNullOrBlank()) tr("尚未安装")
        else trf("已安装版本 {0}", installedVersion)
    )
    if (downloadBytes != null) {
        lines.add(trf("下载大小 {0}（.csgame 安装包）", formatSize(downloadBytes)))
    }
    if (installBytes != null) {
        lines.add(trf("安装占用 {0}（解压后的游戏文件，不含存档）", formatSize(installBytes)))
    }
    if (downloadBytes != null && installBytes != null) {
        lines.add(tr("下载大小是安装包大小；安装占用是解压后的游戏文件大小，两者不同。"))
    }
    return lines.joinToString("\n")
}
