package com.childhoodsave.app

/**
 * 手动数据源发生连接失败时，询问用户是否切换到另一个源并重试。
 * 自动模式已经自行回退，不显示此提示；校验失败也不会被误报为“无法连接”。
 * @return true 表示已经显示切换提示（调用方不再显示普通错误框）。
 */
internal fun MainActivity.showSourceSwitchPrompt(error: Throwable, retry: () -> Unit): Boolean {
    if (!error.isConnectionFailure()) return false
    val selected = DownloadSourceSettings.selected(this)
    val alternate = DownloadSourceSettings.alternate(selected) ?: return false
    val alternateConfigured = DownloadSourceSettings.catalogUrl(alternate) != null ||
        DownloadSourceSettings.launcherUrl(alternate) != null
    if (!alternateConfigured) return false
    showThemedDialog(
        title = tr("数据源无法连接"),
        message = trf(
            "当前数据源 {0} 无法连接。是否切换到 {1} 并重试？",
            selected.label(), alternate.label()
        ),
        positive = trf("切换到 {0} 并重试", alternate.label()),
        negative = tr("取消"),
        onPositive = {
            DownloadSourceSettings.setSelected(this, alternate)
            onDownloadSourceChanged()
            retry()
        }
    )
    return true
}
