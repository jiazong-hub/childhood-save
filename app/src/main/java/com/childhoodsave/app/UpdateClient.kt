package com.childhoodsave.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.URL
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicBoolean

internal object UpdateClient {
    private val busy = AtomicBoolean()
    val isConfigured: Boolean get() = BuildConfig.LAUNCHER_UPDATE_URL.isNotBlank()

    internal data class Release(
        val code: Long,
        val name: String,
        val page: URL,
        val download: VerifiedDownload?
    )

    internal fun parse(text: String): Release {
        val update = JSONObject(text).getJSONObject("launcher")
        val code = update.getLong("versionCode")
        require(code > 0) { "版本号无效" }
        val name = update.getString("versionName")
        require(name.isNotBlank()) { "版本名称为空" }
        val page = githubReleaseUrl(update.getString("releaseUrl"))
        val download = update.optJSONObject("download")?.let {
            val url = githubReleaseUrl(it.getString("url"))
            val repo = page.path.substringBefore("/releases/")
            require(url.path.startsWith("$repo/releases/download/") && url.path.endsWith(".apk", true)) {
                "APK 必须来自同一 GitHub 仓库的发布附件"
            }
            VerifiedDownload(url.toString(), it.getLong("bytes"), it.getString("sha256"))
        }
        return Release(code, name, page, download)
    }

    private fun githubReleaseUrl(address: String): URL = URL(address).also {
        require(it.protocol == "https" && it.host.equals("github.com", true) &&
            it.userInfo == null && it.port in listOf(-1, 443) &&
            it.path.matches(Regex("/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+/releases/.+"))
        ) { "GitHub 发布地址无效" }
    }

    fun check(activity: MainActivity) {
        if (!busy.compareAndSet(false, true)) return activity.toast("更新操作正在进行")
        val local = activity.packageManager.getPackageInfo(activity.packageName, 0)
        activity.toast("正在检查更新")
        Thread {
            val result = runCatching {
                OnlineCatalog.readHttps(BuildConfig.LAUNCHER_UPDATE_URL) { input ->
                    val bytes = ByteArray(64 * 1024 + 1)
                    var size = 0
                    while (size < bytes.size) {
                        val count = input.read(bytes, size, bytes.size - size)
                        if (count < 0) break
                        size += count
                    }
                    require(size < bytes.size) { "更新信息过大" }
                    parse(String(bytes, 0, size, Charsets.UTF_8))
                }
            }
            busy.set(false)
            activity.runOnUiThread {
                if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
                result.onSuccess { release ->
                    if (release.code <= local.longVersionCode) {
                        activity.showThemedDialog("检查更新", "当前版本 ${local.versionName} 已是最新版本。")
                    } else {
                        val file = release.download
                        val size = file?.let { "，下载 ${formatSize(it.bytes)}" }.orEmpty()
                        activity.showThemedDialog(
                            "发现新版本",
                            "当前版本 ${local.versionName}，可更新至 ${release.name}$size。",
                            positive = if (file == null) "查看发布页" else "下载更新",
                            negative = "以后再说",
                            neutral = if (file == null) null else "发布说明",
                            onPositive = {
                                if (file == null) openReleasePage(activity, release)
                                else download(activity, release, file)
                            },
                            onNeutral = { openReleasePage(activity, release) }
                        )
                    }
                }.onFailure {
                    activity.showThemedDialog(
                        "检查失败",
                        friendlyErrorMessage(it),
                        positive = "重试",
                        negative = "取消",
                        onPositive = { check(activity) }
                    )
                }
            }
        }.start()
    }

    private fun download(activity: MainActivity, release: Release, download: VerifiedDownload) {
        if (!busy.compareAndSet(false, true)) return activity.toast("更新操作正在进行")
        val cancelled = AtomicBoolean(false)
        val progress = activity.showTaskProgress(
            title = "下载启动器更新",
            message = "正在连接发布源…",
            indeterminate = true,
            cancelLabel = "取消",
            onCancel = { cancelled.set(true) }
        )
        Thread {
            val result = runCatching {
                val dir = File(activity.cacheDir, "launcher-updates").apply { mkdirs() }
                val apk = File.createTempFile("launcher-", ".apk", dir)
                try {
                    download.writeTo(
                        target = apk,
                        progress = { value ->
                            activity.runOnUiThread {
                                if (!activity.isDestroyed) progress.update("正在下载 ${value}%", value)
                            }
                        },
                        onVerifying = {
                            activity.runOnUiThread {
                                if (!activity.isDestroyed) {
                                    progress.disableCancel()
                                    progress.update("正在校验安装包…", null, announce = true)
                                }
                            }
                        },
                        isCancelled = { cancelled.get() }
                    )
                    activity.runOnUiThread {
                        if (!activity.isDestroyed) progress.update("正在核对版本与签名…", null, announce = true)
                    }
                    verifyArchive(activity, apk, release.code)
                    apk
                } catch (error: Exception) {
                    apk.delete()
                    throw error
                }
            }
            busy.set(false)
            activity.runOnUiThread {
                if (activity.isFinishing || activity.isDestroyed) {
                    activity.closeTaskProgress(progress)
                    result.getOrNull()?.delete()
                    return@runOnUiThread
                }
                activity.closeTaskProgress(progress)
                result.onSuccess { activity.prepareInstall(it) }.onFailure {
                    if (it is CancellationException) {
                        activity.toast("已取消下载启动器更新")
                    } else {
                        activity.showThemedDialog(
                            "更新下载失败", friendlyErrorMessage(it),
                            positive = "重试", negative = "取消", neutral = "发布页",
                            onPositive = { download(activity, release, download) },
                            onNeutral = { openReleasePage(activity, release) }
                        )
                    }
                }
            }
        }.start()
    }

    private fun verifyArchive(activity: MainActivity, file: File, version: Long) {
        val pm = activity.packageManager
        val flags = PackageManager.GET_SIGNING_CERTIFICATES
        val current = pm.getPackageInfo(activity.packageName, flags)
        val candidate = pm.getPackageArchiveInfo(file.absolutePath, flags) ?: error("下载的文件不是可识别的 APK")
        require(candidate.packageName == current.packageName &&
            candidate.longVersionCode == version && version > current.longVersionCode
        ) { "APK 应用标识或版本不一致" }
        val installedSigners = current.signingInfo?.apkContentsSigners.orEmpty().toSet()
        val candidateSigners = candidate.signingInfo?.apkContentsSigners.orEmpty().toSet()
        require(installedSigners.isNotEmpty() && installedSigners == candidateSigners) { "APK 签名与已安装版本不一致" }
    }

    fun openInstaller(activity: MainActivity, apk: File) {
        try {
            val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.updates", apk)
            activity.startActivity(Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            })
        } catch (_: ActivityNotFoundException) {
            activity.showThemedDialog("无法打开系统安装器", "请从 GitHub 发布页获取 APK。")
        } catch (_: SecurityException) {
            activity.showThemedDialog("系统未允许安装", "请检查此应用的安装权限。")
        }
    }

    private fun openReleasePage(activity: MainActivity, release: Release) {
        try {
            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(release.page.toString())))
        } catch (_: ActivityNotFoundException) {
            activity.showThemedDialog("无法打开发布页", release.page.toString())
        }
    }
}
