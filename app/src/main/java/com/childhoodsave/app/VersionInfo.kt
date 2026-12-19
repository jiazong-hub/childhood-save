package com.childhoodsave.app

/** 按实际点击动作返回按钮文案，避免「获取」掩盖下载与本地导入的区别。 */
fun gameActionLabel(installed: Boolean, hasDownload: Boolean, builtin: Boolean = false): String = when {
    installed -> "开始游戏"
    hasDownload -> "下载"
    builtin -> "安装示例"
    else -> "本地导入"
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
    lines.add("版本 $version（versionCode $versionCode）")
    lines.add(if (installedVersion.isNullOrBlank()) "尚未安装" else "已安装版本 $installedVersion")
    if (downloadBytes != null) lines.add("下载大小 ${formatSize(downloadBytes)}（.csgame 安装包）")
    if (installBytes != null) lines.add("安装占用 ${formatSize(installBytes)}（解压后的游戏文件，不含存档）")
    if (downloadBytes != null && installBytes != null) {
        lines.add("下载大小是安装包大小；安装占用是解压后的游戏文件大小，两者不同。")
    }
    return lines.joinToString("\n")
}
