package com.childhoodsave.app

/** All source-related notices share this one dialog style/title. */
private fun MainActivity.showDownloadSourceUnavailable(
    message: String,
    positive: String,
    onPositive: () -> Unit
) {
    showThemedDialog(
        title = tr("下载源不可用"),
        message = message,
        positive = positive,
        negative = tr("取消"),
        onPositive = onPositive
    )
}

/**
 * 手动源连接失败时，询问用户是否切换到另一个全局配置的源。
 * 适用于目录、启动器更新等没有单个文件可用源信息的请求。
 * @return true 表示已经显示切换提示（调用方不再显示普通错误框）。
 */
internal fun MainActivity.showSourceSwitchPrompt(error: Throwable, retry: () -> Unit): Boolean {
    if (!error.isConnectionFailure()) return false
    val selected = DownloadSourceSettings.selected(this)
    val alternate = DownloadSourceSettings.alternate(selected) ?: return false
    val alternateConfigured = DownloadSourceSettings.catalogUrl(alternate) != null ||
        DownloadSourceSettings.launcherUrl(alternate) != null
    if (!alternateConfigured) return false
    showDownloadSourceUnavailable(
        trf(
            "当前数据源 {0} 无法连接。是否切换到 {1} 并重试？",
            selected.label(), alternate.label()
        ),
        trf("切换到 {0} 并重试", alternate.label())
    ) {
        DownloadSourceSettings.setSelected(this, alternate)
        onDownloadSourceChanged()
        retry()
    }
    return true
}

/**
 * Before a game download starts: the selected manual source has no address for this game,
 * but another source does. Ask before touching the network; AUTO never needs this.
 * @return true when a dialog was shown and the caller must stop this attempt.
 */
internal fun MainActivity.handleGameSourcePreflight(download: VerifiedDownload, retry: () -> Unit): Boolean {
    val selected = DownloadSourceSettings.selected(this)
    val plan = planDownloadSources(selected, download.availableSources())
    if (plan.attempts.isNotEmpty()) return false
    val target = plan.switchTo
    if (target == null) {
        showThemedDialog(
            title = tr("下载源不可用"),
            message = tr("此游戏没有可用的下载地址，请刷新目录后再试。")
        )
        return true
    }
    showDownloadSourceUnavailable(
        trf("该游戏仅提供 {0} 下载。当前下载源为 {1}，是否切换到 {0} 并下载？", target.label(), selected.label()),
        trf("切换到 {0} 并下载", target.label())
    ) {
        DownloadSourceSettings.setSelected(this, target)
        onDownloadSourceChanged()
        retry()
    }
    return true
}

/**
 * A game download failed during its DOWNLOAD phase.
 * - Manual source + real alternate mirror for this game: offer to switch and retry.
 * - AUTO or GitHub-only with no alternate: explain which source failed; retry only.
 * - Non-connection errors (for example SHA mismatch) are left to the normal failure dialog.
 * @return true when this function showed its own dialog.
 */
internal fun MainActivity.handleGameDownloadFailure(
    error: Throwable,
    download: VerifiedDownload,
    retry: () -> Unit
): Boolean {
    if (!error.isConnectionFailure()) return false
    val selected = DownloadSourceSettings.selected(this)
    val available = download.availableSources()
    val alternate = alternativeDownloadSource(selected, available)
    if (alternate != null) {
        showDownloadSourceUnavailable(
            trf("当前数据源 {0} 无法连接。是否切换到 {1} 并重试？", selected.label(), alternate.label()),
            trf("切换到 {0} 并重试", alternate.label())
        ) {
            DownloadSourceSettings.setSelected(this, alternate)
            onDownloadSourceChanged()
            retry()
        }
        return true
    }
    val message = when {
        available.size == 1 ->
            trf("无法连接 {0}。该游戏仅提供 {0} 下载源，请检查网络后重试。", available.single().label())
        else -> tr("Gitee 和 GitHub 都无法连接，请检查网络后重试。")
    }
    showDownloadSourceUnavailable(message, tr("重试"), retry)
    return true
}
